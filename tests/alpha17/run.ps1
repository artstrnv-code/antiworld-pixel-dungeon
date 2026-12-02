$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([System.IO.Path]::GetTempPath()) ('apd-alpha17-' + [guid]::NewGuid())
New-Item -ItemType Directory $out | Out-Null
try {
    javac --release 11 -d $out core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/VoidRules.java tests/alpha17/Alpha17Test.java
    if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
    java -cp $out Alpha17Test
    if ($LASTEXITCODE -ne 0) { throw 'ALPHA17 rule tests failed' }
} finally { Remove-Item -Recurse -Force $out; Pop-Location }
