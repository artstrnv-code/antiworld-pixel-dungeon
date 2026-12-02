# Verify patched files against the official ALPHA 9 source archive.
$ErrorActionPreference = 'Stop'
$bad = @()
foreach ($line in Get-Content -LiteralPath (Join-Path $PSScriptRoot 'ALPHA9_REPAIR_SHA256.txt') -Encoding UTF8) {
    $parts = $line -split '  ', 2
    $path = Join-Path $PSScriptRoot $parts[1]
    if (!(Test-Path -LiteralPath $path -PathType Leaf) -or ((Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash -ne $parts[0])) {
        $bad += $parts[1]
    }
}
if ($bad.Count -gt 0) {
    $bad | ForEach-Object { Write-Host "Missing or different: $_" }
    throw "$($bad.Count) patched files are missing or different. Extract again with overwrite."
}
Write-Host 'ALPHA 9 patched files: OK'
