param(
    [Parameter(Mandatory=$true)][string]$Project,
    [ValidateSet('Normal', 'Local', 'StudentReadOnly')][string]$Suite = 'Normal',
    [string]$Device = 'emulator-5554',
    [string]$Sdk = "$env:LOCALAPPDATA\Android\Sdk",
    [switch]$CredentialJsonFromStdin,
    [switch]$SkipBuildAndInstall
)
$ErrorActionPreference = 'Stop'
if (-not $Project) { $Project = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path }
$repo = (Resolve-Path -LiteralPath $Project).Path
if ($Device -notmatch '^emulator-\d+$') { throw 'Use an Android emulator for this reviewed workflow.' }
$adb = Join-Path $Sdk 'platform-tools/adb.exe'
if (-not (Test-Path -LiteralPath $adb)) { throw 'Android SDK adb was not found.' }
$email = $null; $password = $null; $credentialJson = $null; $mapped = $false
# Read piped input before Gradle/ADB can inherit and consume the same stdin stream.
if ($Suite -eq 'StudentReadOnly' -and $CredentialJsonFromStdin) {
    $privateInput = [Console]::In.ReadToEnd() | ConvertFrom-Json
    $email = [string]$privateInput.email; $password = [string]$privateInput.password
    $privateInput = $null
}
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$evidenceDir = Join-Path $repo 'docs/qa/evidence'
New-Item -ItemType Directory -Path $evidenceDir -Force | Out-Null
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$evidence = Join-Path $evidenceDir "latest-main-$Suite-$stamp-instrumentation.txt"
$utf8 = [System.Text.UTF8Encoding]::new($false)
Push-Location $repo
try {
    $runner = 'androidx.test.runner.AndroidJUnitRunner'
    $buildArgs = @(':app:assembleDebug', ':app:assembleDebugAndroidTest', '--max-workers=2', '--console=plain')
    if ($Suite -eq 'Local') {
        $probe = [System.Net.Sockets.TcpClient]::new()
        try { $probe.Connect('127.0.0.1',8085) }
        catch { throw 'Start the local demo Firestore emulator on 8085 first.' }
        finally { $probe.Dispose() }
        $buildArgs += '-PqaLocalFirestore=true'
        $runner = 'com.example.myapplication.LocalFirestoreTestRunner'
    }
    if (-not $SkipBuildAndInstall) {
        & .\gradlew.bat @buildArgs
        if ($LASTEXITCODE -ne 0) { throw 'App/test build failed.' }
        & $adb -s $Device install -r app/build/outputs/apk/debug/app-debug.apk
        if ($LASTEXITCODE -ne 0) { throw 'App install failed.' }
        & $adb -s $Device install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
        if ($LASTEXITCODE -ne 0) { throw 'Test install failed.' }
    }
    $registered = (& $adb -s $Device shell pm list instrumentation) -join "`n"
    if (-not $registered.Contains("com.scpd_tracker.myapplication.test/$runner")) {
        throw 'Installed test APK has a different runner. Rebuild without SkipBuildAndInstall.'
    }
    $extra = @()
    if ($Suite -eq 'Local') {
        & $adb -s $Device reverse tcp:8085 tcp:8085
        if ($LASTEXITCODE -ne 0) { throw 'Local database port mapping failed.' }
        $mapped = $true
        $classes = 'com.example.myapplication.PersonBLocalAttendancePersistenceTest,com.example.myapplication.PersonBLocalAttendanceUiTest'
        $extra = @('-e','qaLocalFirestore','true')
    } elseif ($Suite -eq 'StudentReadOnly') {
        if (-not $CredentialJsonFromStdin) {
            $email = Read-Host 'Approved student email (not written to evidence)'
            $securePassword = Read-Host 'Approved student password' -AsSecureString
            $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
            try { $password = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
            finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
        }
        if ([string]::IsNullOrWhiteSpace($email) -or [string]::IsNullOrEmpty($password)) {
            throw 'Approved credentials were not supplied.'
        }
        # Keep MainApp from scheduling device notification work while inspecting live data.
        & $adb -s $Device shell pm revoke com.scpd_tracker.myapplication android.permission.POST_NOTIFICATIONS 2>$null
        & $adb -s $Device shell run-as com.scpd_tracker.myapplication rm -f files/qa-student-fixture-observations.json
        $credentialJson = @{email=$email;password=$password} | ConvertTo-Json -Compress
        $processInfo = [System.Diagnostics.ProcessStartInfo]::new()
        $processInfo.FileName = $adb
        $processInfo.Arguments = "-s $Device shell `"run-as com.scpd_tracker.myapplication sh -c 'mkdir -p files; cat > files/qa-student-credentials.json'`""
        $processInfo.UseShellExecute = $false
        $processInfo.CreateNoWindow = $true
        $processInfo.RedirectStandardInput = $true
        $processInfo.RedirectStandardOutput = $true
        $processInfo.RedirectStandardError = $true
        $privateTransfer = [System.Diagnostics.Process]::new()
        $privateTransfer.StartInfo = $processInfo
        [void]$privateTransfer.Start()
        $privateTransfer.StandardInput.WriteLine($credentialJson)
        $privateTransfer.StandardInput.Close()
        if (-not $privateTransfer.WaitForExit(15000) -or $privateTransfer.ExitCode -ne 0) {
            throw 'Could not transfer the private runtime credentials.'
        }
        $privateTransfer.Dispose(); $credentialJson = $null
        $classes = 'com.example.myapplication.PersonBLiveStudentReadOnlyTest'
        $extra = @('-e','qaLiveStudent','true')
    }
    if ($Suite -eq 'Normal') { $classes = 'com.example.myapplication.PersonAAccessControlUatTest,com.example.myapplication.PersonAAuthenticationUatTest,com.example.myapplication.PersonABookingUatTest,com.example.myapplication.PersonADeviceSecurityUatTest,com.example.myapplication.PersonAEventDiscoveryUatTest,com.example.myapplication.PersonAEventLifecycleUatTest,com.example.myapplication.PersonAGapUatTest,com.example.myapplication.PersonANiceToHaveUatTest,com.example.myapplication.PersonAReminderUatTest,com.example.myapplication.PersonBReadinessTest,com.example.myapplication.PersonBStatisticsAndAttendanceUiTest,com.example.myapplication.PersonBProjectorSnapshotTest,com.example.myapplication.ui.user.ProfileContentTest' }
    $lines = foreach ($className in ($classes -split ',')) {
        & $adb -s $Device shell am instrument -w -r @extra -e class $className "com.scpd_tracker.myapplication.test/$runner"
    }
    $safeText = $lines -join "`n"
    if ($email) { $safeText = $safeText.Replace($email,'[test-student]') }
    if ($password) { $safeText = $safeText.Replace($password,'[REDACTED]') }
    [IO.File]::WriteAllText($evidence,$safeText+"`n",$utf8)
    Write-Output $safeText
    $metadata = @{snapshot=(& git rev-parse HEAD);suite=$Suite;runner=$runner;device=$Device;credentialRedacted=($Suite -eq 'StudentReadOnly');runComplete=$safeText.Contains('INSTRUMENTATION_CODE: -1')}
    if ($Suite -eq 'StudentReadOnly') {
        & $adb -s $Device shell run-as com.scpd_tracker.myapplication test -f files/qa-student-fixture-observations.json
        $fixtureText = ''
        if ($LASTEXITCODE -eq 0) {
            $fixtureText = (& $adb -s $Device shell run-as com.scpd_tracker.myapplication cat files/qa-student-fixture-observations.json) -join ""
        }
        if ($fixtureText) {
            $fixtures = $fixtureText | ConvertFrom-Json
            $metadata.ownParticipantRecordCount = [int]$fixtures.ownParticipantRecordCount
            $metadata.hasCompletedAttendanceFixture = [bool]$fixtures.hasCompletedAttendanceFixture
        }
    }
    [IO.File]::WriteAllText(($evidence -replace '-instrumentation.txt$','-environment.json'),($metadata | ConvertTo-Json),$utf8)
    Write-Host "Evidence saved: $evidence"
    if (-not $metadata.runComplete) { throw 'Instrumentation did not complete; preserve this launch separately before retrying.' }
    Write-Host 'Read the test outcomes above. Successful compilation is not an acceptance pass.'
} finally {
    if ($mapped) { & $adb -s $Device reverse --remove tcp:8085 }
    if ($Suite -eq 'StudentReadOnly') {
        & $adb -s $Device shell run-as com.scpd_tracker.myapplication rm -f files/qa-student-credentials.json files/qa-student-fixture-observations.json 2>$null
    }
    $email=$null; $password=$null; $credentialJson=$null
    Pop-Location
}
