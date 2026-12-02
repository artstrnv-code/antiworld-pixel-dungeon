$ErrorActionPreference='Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out=Join-Path ([System.IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    & javac --release 11 -d $out core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/CatacombLayout.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/BarberRules.java tests/alpha15/Alpha15Test.java
    if($LASTEXITCODE -ne 0){throw 'javac failed'}
    & java -cp $out Alpha15Test
    if($LASTEXITCODE -ne 0){throw 'ALPHA15 tests failed'}
} finally { Remove-Item -Recurse -Force $out; Pop-Location }
