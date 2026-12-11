$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
$jbr = 'C:\Program Files\Android\Android Studio\jbr'
if (Test-Path -LiteralPath (Join-Path $jbr 'bin/java.exe')) {
    $env:JAVA_HOME = $jbr
    $env:PATH = (Join-Path $jbr 'bin') + ';' + $env:PATH
}
Push-Location $repo
try {
    & npm.cmd exec --yes --package=firebase-tools@15.38.1 -- firebase emulators:start --only firestore --project demo-sqa-local --config docs/qa/local-emulator/firebase.json
    if ($LASTEXITCODE -ne 0) { throw 'Local Firestore emulator failed.' }
} finally { Pop-Location }
