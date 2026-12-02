# Independent tests only. Print one summary per suite unless -Detailed is used.
param([switch]$Detailed)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $total = 0
    foreach ($suite in @('meta', 'routes', 'content', 'bosses', 'keys', 'difficulty', 'alpha91', 'alpha92', 'alpha93', 'alpha931', 'alpha141', 'alpha15', 'alpha16')) {
        # Run a child PowerShell; preserve stderr for error diagnostics on PS 5.1.
        $ErrorActionPreference = 'Continue'
        try {
            $lines = @(& powershell -NoProfile -ExecutionPolicy Bypass -File "tests/$suite/run.ps1" 2>&1)
            $code = $LASTEXITCODE
        } finally { $ErrorActionPreference = 'Stop' }
        if ($Detailed -or $code -ne 0) { $lines | ForEach-Object { Write-Host $_ } }
        if ($code -ne 0) { throw "Independent suite failed: $suite" }
        $count = 0
        foreach ($line in $lines) {
            if ([string]$line -match '^ALPHA14\.1: (\d+) geometry') { $count += [int]$Matches[1] } elseif ([string]$line -match '^PASS (\d+) checks$|^Content (?:core|adapter): (\d+) checks passed') {
                if ($Matches[1]) { $count += [int]$Matches[1] } else { $count += [int]$Matches[2] }
            }
        }
        if ($count -eq 0) { throw "Missing test summary: $suite" }
        $total += $count
        Write-Host "[PASS] $suite : $count checks"
    }
    Write-Host "TOTAL: $total checks"
} finally { Pop-Location }
