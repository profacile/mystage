param(
  [string]$EnvFile = (Join-Path $PSScriptRoot "..\.env")
)

if (-not (Test-Path $EnvFile)) {
  $backendEnvFile = Join-Path $PSScriptRoot "..\mystage-backend\.env"
  if (Test-Path $backendEnvFile) {
    $EnvFile = $backendEnvFile
  } else {
    Write-Error "Fichier .env introuvable. Cree-le depuis .env.example a la racine du monorepo avant de demarrer l'application."
    exit 1
  }
}

Get-Content $EnvFile | ForEach-Object {
  $line = $_.Trim()

  if (-not $line -or $line.StartsWith("#")) {
    return
  }

  $separatorIndex = $line.IndexOf("=")
  if ($separatorIndex -lt 1) {
    return
  }

  $name = $line.Substring(0, $separatorIndex).Trim()
  $value = $line.Substring($separatorIndex + 1).Trim()

  if (($value.StartsWith('"') -and $value.EndsWith('"')) -or ($value.StartsWith("'") -and $value.EndsWith("'"))) {
    $value = $value.Substring(1, $value.Length - 2)
  }

  [Environment]::SetEnvironmentVariable($name, $value, "Process")
}
