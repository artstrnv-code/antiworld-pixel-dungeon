# Standalone J+- CLI. Requires JDK 11 or newer, not Gradle.
param([string]$Code)
$ErrorActionPreference = 'Stop'
$src = Join-Path $PSScriptRoot 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/jpm'
$out = Join-Path ([System.IO.Path]::GetTempPath()) ('apd-jpm-' + [guid]::NewGuid())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    $files = @(Get-ChildItem $src -Filter '*.java' | ForEach-Object FullName)
    & javac --release 11 -d $out @files
    if ($LASTEXITCODE -ne 0) { throw 'J+- compilation failed' }
    if ($PSBoundParameters.ContainsKey('Code')) {
        & java -cp $out com.shatteredpixel.shatteredpixeldungeon.jpm.JpmCli $Code
    } else {
        & java -cp $out com.shatteredpixel.shatteredpixeldungeon.jpm.JpmCli
    }
    if ($LASTEXITCODE -ne 0) { throw 'J+- execution failed' }
} finally { Remove-Item -Recurse -Force $out -ErrorAction SilentlyContinue }
