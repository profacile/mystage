$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Set-Location (Join-Path $repoRoot "mystage-frontend")

Write-Host "Frontend MyStage: demarrage Angular sur http://localhost:4200..."
npm start
