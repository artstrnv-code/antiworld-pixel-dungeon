$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    & javac --release 11 -d $out 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ForgeRules.java' 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ForgeSafety.java' 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/GnomeOpticsRules.java' 'tests/alpha141/Alpha141Test.java'
    if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
    & java -cp $out Alpha141Test
    if ($LASTEXITCODE -ne 0) { throw 'Alpha141Test failed' }
} finally { Remove-Item $out -Recurse -Force; Pop-Location }
