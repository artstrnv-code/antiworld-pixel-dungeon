# Verify that the installed core Java sources match the original ALPHA16 archive.
$ErrorActionPreference = 'Stop'
$manifest = Join-Path $PSScriptRoot 'ALPHA16_CORE_SHA256.txt'
$expected = @{}
$bad = 0
foreach ($line in Get-Content -LiteralPath $manifest) {
    $parts = $line -split '  ', 2
    $relative = $parts[1].Replace('/', '\')
    $expected[$relative] = $true
    $path = Join-Path $PSScriptRoot $relative
    if (!(Test-Path -LiteralPath $path -PathType Leaf)) {
        Write-Host "MISSING: $relative"; $bad++; continue
    }
    if ((Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash -ne $parts[0]) {
        Write-Host "MISMATCH: $relative"; $bad++
    }
}
$source = Join-Path $PSScriptRoot 'core\src\main\java'
Get-ChildItem -LiteralPath $source -Filter '*.java' -File -Recurse | ForEach-Object {
    $relative = $_.FullName.Substring($PSScriptRoot.Length + 1)
    if (!$expected.ContainsKey($relative)) {
        Write-Host "EXTRA: $relative"; $bad++
    }
}
if ($bad -ne 0) { throw "ALPHA16 core verification failed: $bad discrepancy(s)." }
Write-Host "PASS: $($expected.Count) core Java files match ALPHA16."
