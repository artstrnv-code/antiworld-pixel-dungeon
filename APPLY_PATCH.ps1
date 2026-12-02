param([string]$ProjectRoot = $PSScriptRoot)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath $ProjectRoot).Path
$source = (Resolve-Path -LiteralPath $PSScriptRoot).Path
$overlay = $root -eq $source
$manifest = Get-Content -LiteralPath (Join-Path $source 'manifest.json') -Raw | ConvertFrom-Json
function Hash-File([string]$p) {
    if (Test-Path -LiteralPath $p -PathType Leaf) { return (Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash.ToLowerInvariant() }
    return $null
}
if (!(Test-Path -LiteralPath (Join-Path $root 'core/build.gradle') -PathType Leaf)) { throw 'Not an APD project root.' }
# Validate ALL files before deleting or copying anything.
foreach ($e in $manifest.files) {
    $dst = Join-Path $root $e.path
    $current = Hash-File $dst
    if ($null -ne $e.after) {
        $src = Join-Path $source $e.path
        if ((Hash-File $src) -ne $e.after) { throw "Missing or invalid patch file: $($e.path). Extract the entire ZIP again and replace files." }
        if (!$overlay -and $current -ne $e.before -and $current -ne $e.after) { throw "Unexpected local file: $($e.path). Back up and resolve before applying." }
    } elseif ($null -ne $current -and $current -ne $e.before) {
        throw "Obsolete file has local modifications: $($e.path). Back up and resolve before applying."
    }
}
# In overlay mode files are already in place; never copy a file onto itself.
if (!$overlay) {
    foreach ($e in $manifest.files) {
        if ($null -ne $e.after) {
            $dst = Join-Path $root $e.path
            $src = Join-Path $source $e.path
            if ((Hash-File $dst) -ne $e.after) {
                New-Item -ItemType Directory -Path (Split-Path -Parent $dst) -Force | Out-Null
                Copy-Item -LiteralPath $src -Destination $dst -Force
            }
        }
    }
}
# Confirm the complete payload is installed before removing obsolete classes.
foreach ($e in $manifest.files) {
    if ($null -ne $e.after -and (Hash-File (Join-Path $root $e.path)) -ne $e.after) { throw "Verification failed: $($e.path)" }
}
foreach ($e in $manifest.files) {
    if ($null -eq $e.after) {
        $dst = Join-Path $root $e.path
        if (Test-Path -LiteralPath $dst) { Remove-Item -LiteralPath $dst }
        if (Test-Path -LiteralPath $dst) { throw "Could not remove: $($e.path)" }
    }
}
Write-Host 'ALPHA 15 patch verified and applied. Run .\RUN.ps1 -Dev -Clean from the project root.'
