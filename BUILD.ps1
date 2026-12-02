# Build the desktop JAR without independent tests.
param([switch]$Clean, [switch]$Offline, [switch]$Dev)
$ErrorActionPreference = 'Stop'
$utf8 = New-Object System.Text.UTF8Encoding($false)
[Console]::InputEncoding = $utf8
[Console]::OutputEncoding = $utf8
$OutputEncoding = $utf8
if ($env:OS -eq 'Windows_NT') { & chcp.com 65001 | Out-Null }
Push-Location $PSScriptRoot
try {
    $gradleArgs = @('--console=plain')
    if ($Clean) { $gradleArgs += @('--no-build-cache', '--no-configuration-cache', 'clean') }
    if ($Offline) { $gradleArgs += '--offline' }
    if ($Dev) { $gradleArgs += '-PapdDev=true' }
    $gradleArgs += ':desktop:release'
    & .\gradlew.bat @gradleArgs
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed (exit $LASTEXITCODE). See output above." }
} finally { Pop-Location }
