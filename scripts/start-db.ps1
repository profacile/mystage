$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
. (Join-Path $PSScriptRoot "load-env.ps1") -EnvFile (Join-Path $repoRoot ".env")

Set-Location $repoRoot

if (-not $env:MAIL_HOST) {
  $env:MAIL_HOST = "smtp.example.com"
}
if (-not $env:MAIL_USERNAME) {
  $env:MAIL_USERNAME = "dev@mystage.local"
}
if (-not $env:MAIL_PASSWORD) {
  $env:MAIL_PASSWORD = "dev-password"
}

Write-Host "Base PostgreSQL MyStage: demarrage sur localhost:5433..."
docker compose -f compose.yml -f compose.dev.yml up -d database
