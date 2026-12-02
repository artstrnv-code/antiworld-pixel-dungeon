# Explicit full verification; regular RUN.ps1 and BUILD.ps1 do not run tests.
param([switch]$Offline, [switch]$Detailed)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    & .\TEST.ps1 -Detailed:$Detailed
    & .\BUILD.ps1 -Offline:$Offline
    Write-Host 'Independent tests and desktop build passed. Runtime testing is still required.'
} finally { Pop-Location }
