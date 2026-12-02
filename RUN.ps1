# Build and launch without independent tests.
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
    $gradleArgs += ':desktop:prepareConsoleLaunch'
    & .\gradlew.bat @gradleArgs
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed (exit $LASTEXITCODE). See output above." }
    $launch = [IO.File]::ReadAllLines((Join-Path $PSScriptRoot 'desktop\build\apd-launch-classpath.txt'), $utf8)
    $java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\java.exe' } else { 'java.exe' }
    $gameArgs = @('-Dfile.encoding=UTF-8','-Dstdout.encoding=UTF-8','-Dstderr.encoding=UTF-8', "-DSpecification-Title=$($launch[1])", "-DImplementation-Title=$($launch[2])", "-DSpecification-Version=$($launch[3])", "-DImplementation-Version=$($launch[4])", '-cp', $launch[0], 'com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopLauncher')
    & $java @gameArgs
    if ($LASTEXITCODE -ne 0) { throw "Game failed (exit $LASTEXITCODE)." }
} finally { Pop-Location }
