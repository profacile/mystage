$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Set-Location (Join-Path $repoRoot "mystage-frontend")

Write-Host "Frontend MyStage: demarrage Angular sur http://localhost:4200..."
$npm = "npm"
$nodeDir = "C:\Program Files\nodejs"
$nodeNpm = "C:\Program Files\nodejs\npm.cmd"
if (Test-Path $nodeNpm) {
  $env:Path = "$nodeDir;$env:Path"
  $npm = $nodeNpm
}

& $npm start
