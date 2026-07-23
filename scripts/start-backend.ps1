$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
. (Join-Path $PSScriptRoot "load-env.ps1") -EnvFile (Join-Path $repoRoot ".env")

Set-Location (Join-Path $repoRoot "mystage-backend")

$port = $env:PORT
if (-not $port) {
  $port = "8080"
}

Write-Host "Backend MyStage: demarrage Spring Boot sur le port $port..."
if ($env:ADMIN_REGISTRATION_TOKEN) {
  Write-Host "Token inscription admin: charge"
} else {
  Write-Warning "Token inscription admin absent. Ajoute ADMIN_REGISTRATION_TOKEN dans .env puis relance ce script."
}
.\mvnw.cmd spring-boot:run
