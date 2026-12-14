param(
 [Parameter(Mandatory=$true)][string]$Project,
 [Parameter(Mandatory=$true)][string]$Runtime
)
$ErrorActionPreference='Stop'
$projectPath=(Resolve-Path -LiteralPath $Project).Path
$commit=(& git -C $projectPath rev-parse HEAD).Trim()
if ($commit -ne '572550dfd3485a7ab6e6a6a7b6dbc0ad3595112b') { throw 'Use the assessed 572550d checkout.' }
$runtimePath=[IO.Path]::GetFullPath($Runtime)
New-Item -ItemType Directory -Path (Join-Path $runtimePath 'functions') -Force | Out-Null
foreach ($name in @('index.js','package.json','package-lock.json')) {
 Copy-Item -LiteralPath (Join-Path $projectPath "functions/$name") -Destination (Join-Path $runtimePath "functions/$name")
}
foreach ($name in @('firebase.json','firestore.rules','seed.cjs')) {
 Copy-Item -LiteralPath (Join-Path $PSScriptRoot $name) -Destination (Join-Path $runtimePath $name)
}
Push-Location (Join-Path $runtimePath 'functions')
try { & npm ci --no-audit --no-fund; if ($LASTEXITCODE -ne 0) {throw 'npm ci failed.'} }
finally { Pop-Location }
Write-Output 'Prepared unchanged pinned functions. Start the demo emulators as documented; never deploy the fixture rules.'
