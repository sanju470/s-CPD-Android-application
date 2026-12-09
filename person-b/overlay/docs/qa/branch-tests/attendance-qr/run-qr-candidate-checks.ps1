param(
    [Parameter(Mandatory = $true)][string]$Project,
    [string]$Device = 'emulator-5554',
    [string]$Sdk = "$env:LOCALAPPDATA\Android\Sdk"
)
$ErrorActionPreference = 'Stop'
$projectRoot = (Resolve-Path -LiteralPath $Project).Path
$productionFile = Join-Path $projectRoot 'app/src/main/java/com/example/myapplication/attendance/AttendanceToken.kt'
if (-not (Test-Path -LiteralPath $productionFile)) {
    throw 'Use a separate checkout of attendance-qr (reviewed b285e68). Main does not have these APIs.'
}
$dest = Join-Path $projectRoot 'app/src/androidTest/java/com/example/myapplication'
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'PersonBQrBranchTest.kt') -Destination $dest
# This runner sits under docs/qa/branch-tests/attendance-qr, so find overlay/app via four parents.
$overlayRoot = (Resolve-Path (Join-Path $PSScriptRoot '../../../..')).Path
$readiness = Join-Path $overlayRoot 'app/src/androidTest/java/com/example/myapplication/PersonBReadinessTest.kt'
if (-not (Test-Path -LiteralPath $readiness)) { throw 'PersonBReadinessTest.kt is missing from the supplied overlay.' }
if ((Resolve-Path -LiteralPath $readiness).Path -ne (Join-Path $dest 'PersonBReadinessTest.kt')) {
    Copy-Item -LiteralPath $readiness -Destination $dest
}
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$adb = Join-Path $Sdk 'platform-tools/adb.exe'
Push-Location $projectRoot
try {
    & .\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest --max-workers=2 --console=plain
    if ($LASTEXITCODE -ne 0) { throw 'Candidate APK build failed.' }
    & $adb -s $Device install -r app/build/outputs/apk/debug/app-debug.apk
    if ($LASTEXITCODE -ne 0) { throw 'Candidate app install failed.' }
    & $adb -s $Device install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
    if ($LASTEXITCODE -ne 0) { throw 'Candidate test install failed.' }
    $classes = 'com.example.myapplication.attendance.AttendanceTokenTest,com.example.myapplication.PersonBQrBranchTest,com.example.myapplication.PersonBReadinessTest'
    $stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
    $evidence = Join-Path $overlayRoot "docs/qa/evidence/qr-candidate-$stamp-instrumentation.txt"
    $lines = & $adb -s $Device shell am instrument -w -r -e class $classes com.scpd_tracker.myapplication.test/androidx.test.runner.AndroidJUnitRunner
    $lines | Tee-Object -FilePath $evidence
    Write-Host "Read the actual outcomes, including requirement failures, in $evidence"
    if (($lines -join "`n") -notmatch 'INSTRUMENTATION_CODE: -1') { throw 'Instrumentation did not complete normally.' }
    # Deliberately retain assertion failures. A build or ADB exit code is not a UAT pass.
} finally { Pop-Location }
