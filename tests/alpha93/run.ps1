$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    & javac --release 11 -d $out 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/TaintedRogueRules.java' 'tests/alpha93/Alpha93Test.java'
    if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
    & java -cp $out Alpha93Test
    if ($LASTEXITCODE -ne 0) { throw 'Alpha93Test failed' }
} finally { Remove-Item $out -Recurse -Force; Pop-Location }
