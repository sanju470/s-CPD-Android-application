param(
    [string]$Device = 'emulator-5554',
    [string]$Sdk = "$env:LOCALAPPDATA\Android\Sdk",
    [ValidateSet('Persistence', 'ConnectedUi')][string]$Suite = 'Persistence'
)
$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
$adb = Join-Path $Sdk 'platform-tools/adb.exe'
if (-not $Device.StartsWith('emulator-')) { throw 'Use an Android emulator for this local-only test configuration.' }
if (-not (Test-Path -LiteralPath $adb)) { throw "Android SDK adb not found at $adb" }
$probe = [System.Net.Sockets.TcpClient]::new()
try { $probe.Connect('127.0.0.1', 8085) }
catch { throw 'Start start-local-firestore.ps1 first and wait for All emulators ready.' }
finally { $probe.Dispose() }
$jbr = 'C:\Program Files\Android\Android Studio\jbr'
if (Test-Path -LiteralPath (Join-Path $jbr 'bin/java.exe')) { $env:JAVA_HOME = $jbr }
Push-Location $repo
$mapped = $false
try {
    & .\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest -PqaLocalFirestore=true --console=plain
    if ($LASTEXITCODE -ne 0) { throw 'APK build failed.' }
    & $adb -s $Device reverse tcp:8085 tcp:8085
    if ($LASTEXITCODE -ne 0) { throw 'Could not connect Android emulator to local Firestore.' }
    $mapped = $true
    & $adb -s $Device install -r app/build/outputs/apk/debug/app-debug.apk
    if ($LASTEXITCODE -ne 0) { throw 'App APK install failed.' }
    & $adb -s $Device install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
    if ($LASTEXITCODE -ne 0) { throw 'Test APK install failed.' }
    $stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
    $evidence = Join-Path $repo "docs/qa/evidence/local-attendance-$Suite-$stamp-instrumentation.txt"
    $testClass = 'com.example.myapplication.PersonBLocalAttendancePersistenceTest'
    $expected = 5
    if ($Suite -eq 'ConnectedUi') {
        $testClass = 'com.example.myapplication.PersonBLocalAttendanceUiTest'
        $expected = 3
    }
    $lines = & $adb -s $Device shell am instrument -w -r -e qaLocalFirestore true -e class $testClass com.scpd_tracker.myapplication.test/com.example.myapplication.LocalFirestoreTestRunner
    $code = $LASTEXITCODE
    $lines | Tee-Object -FilePath $evidence
    $outputText = $lines -join "`n"
    $okPattern = 'OK \(' + $expected + ' tests\)'
    if ($code -ne 0 -or $outputText -notmatch $okPattern -or $outputText -match 'FAILURES!!!|INSTRUMENTATION_FAILED|Process crashed') {
        throw "Local tests did not report $expected passes. Read $evidence"
    }
    Write-Host "$expected local $Suite checks passed. Evidence: $evidence"
} finally {
    if ($mapped) { & $adb -s $Device reverse --remove tcp:8085 }
    Pop-Location
}
