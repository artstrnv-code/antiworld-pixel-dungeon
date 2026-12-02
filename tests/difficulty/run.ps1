$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    & javac -d $out 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/difficulty/HardRules.java' 'tests/difficulty/HardRulesTest.java'
    if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
    & java -cp $out HardRulesTest
    if ($LASTEXITCODE -ne 0) { throw 'HardRulesTest failed' }
    Write-Host 'PASS 2519 checks'
} finally { Remove-Item $out -Recurse -Force; Pop-Location }
