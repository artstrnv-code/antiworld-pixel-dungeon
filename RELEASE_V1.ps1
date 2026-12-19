<#
Build the V-1 release artifacts on Windows.

Outputs:
  - V-1-release-aligned.apk
  - V-1-release.apk
  - V-1-release-windows-jpackage.zip

The script deliberately does not run Gradle clean: existing build outputs and
downloaded dependencies are useful and are not safe to delete automatically.
#>
[CmdletBinding()]
param(
    [string]$KeystorePath = 'D:\APD-release.jks',
    [string]$KeyAlias = 'apd'
)

$ErrorActionPreference = 'Stop'

function Invoke-Checked {
    param(
        [string]$File,
        [string[]]$Arguments
    )

    & $File @Arguments
    if ($LASTEXITCODE -ne 0) {
        $exitCode = $LASTEXITCODE
        throw "Command failed with exit code ${exitCode}: $File $($Arguments -join ' ')"
    }
}

$projectRoot = (Resolve-Path $PSScriptRoot).Path
$gradle = Join-Path $projectRoot 'gradlew.bat'

if (-not (Test-Path -LiteralPath $gradle -PathType Leaf)) {
    throw "Gradle wrapper not found: $gradle"
}
if (-not (Test-Path -LiteralPath $KeystorePath -PathType Leaf)) {
    throw "Release keystore not found: $KeystorePath"
}

Push-Location $projectRoot
try {
    Write-Host '==> Building release APK with Gradle'
    Invoke-Checked $gradle @('--no-daemon', '--console=plain', ':android:assembleRelease')

    $sdkCandidates = @()
    if ($env:ANDROID_SDK_ROOT) { $sdkCandidates += $env:ANDROID_SDK_ROOT }
    if ($env:ANDROID_HOME) { $sdkCandidates += $env:ANDROID_HOME }
    if ($env:LOCALAPPDATA) { $sdkCandidates += (Join-Path $env:LOCALAPPDATA 'Android\Sdk') }

    $sdkRoot = $sdkCandidates |
        Where-Object { $_ -and (Test-Path -LiteralPath $_ -PathType Container) } |
        Select-Object -First 1
    if (-not $sdkRoot) {
        throw 'Android SDK not found. Set ANDROID_SDK_ROOT or ANDROID_HOME.'
    }

    $buildToolsRoot = Join-Path $sdkRoot 'build-tools'
    $buildTools = Get-ChildItem -LiteralPath $buildToolsRoot -Directory |
        Sort-Object @{ Expression = {
            $numericVersion = [regex]::Match($_.Name, '^\d+(\.\d+){1,3}').Value
            if ($numericVersion) { [version]$numericVersion } else { [version]'0.0' }
        }; Descending = $true } |
        Select-Object -First 1
    if (-not $buildTools) {
        throw "Android build-tools not found under: $buildToolsRoot"
    }

    $zipalign = Join-Path $buildTools.FullName 'zipalign.exe'
    $apksigner = Join-Path $buildTools.FullName 'apksigner.bat'
    if (-not (Test-Path -LiteralPath $zipalign -PathType Leaf)) {
        throw "zipalign.exe not found in: $($buildTools.FullName)"
    }
    if (-not (Test-Path -LiteralPath $apksigner -PathType Leaf)) {
        throw "apksigner.bat not found in: $($buildTools.FullName)"
    }

    $apkDirectory = Join-Path $projectRoot 'android\build\outputs\apk\release'
    $unsignedApk = Get-ChildItem -LiteralPath $apkDirectory -Filter '*.apk' -File |
        Where-Object { $_.Name -notmatch 'V-1-release|aligned|signed' } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1
    if (-not $unsignedApk) {
        throw "Release APK was not found in: $apkDirectory"
    }

    $alignedApk = Join-Path $projectRoot 'V-1-release-aligned.apk'
    $signedApk = Join-Path $projectRoot 'V-1-release.apk'
    Remove-Item -LiteralPath $alignedApk, $signedApk -Force -ErrorAction SilentlyContinue

    Write-Host "==> Aligning $($unsignedApk.Name)"
    Invoke-Checked $zipalign @('-f', '-p', '4', $unsignedApk.FullName, $alignedApk)

    Write-Host '==> Signing V-1-release.apk'
    Invoke-Checked $apksigner @('sign', '--ks', $KeystorePath, '--ks-key-alias', $KeyAlias, '--out', $signedApk, $alignedApk)
    Invoke-Checked $apksigner @('verify', '--verbose', '--print-certs', $signedApk)

    Write-Host '==> Building the Windows jpackage image'
    Invoke-Checked $gradle @('--no-daemon', '--console=plain', ':desktop:jpackageImage')

    $jpackageDirectory = Join-Path $projectRoot 'desktop\build\jpackage'
    if (-not (Test-Path -LiteralPath $jpackageDirectory -PathType Container)) {
        throw "jpackage output directory not found: $jpackageDirectory"
    }

    $windowsZip = Join-Path $projectRoot 'V-1-release-windows-jpackage.zip'
    Remove-Item -LiteralPath $windowsZip -Force -ErrorAction SilentlyContinue
    Compress-Archive -Path (Join-Path $jpackageDirectory '*') -DestinationPath $windowsZip -Force

    Write-Host ''
    Write-Host 'V-1 release artifacts:'
    Get-Item -LiteralPath $alignedApk, $signedApk, $windowsZip |
        Select-Object FullName, Length, LastWriteTime |
        Format-Table -AutoSize
    Get-FileHash -Algorithm SHA256 -LiteralPath $signedApk, $windowsZip |
        Format-Table -AutoSize
}
finally {
    Pop-Location
}
