$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '..\..')
$out = Join-Path ([System.IO.Path]::GetTempPath()) ('apd19-' + [Guid]::NewGuid().ToString())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    javac --release 11 -d $out core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/HardBestiaryRules.java tests/alpha19/Alpha19Test.java
    if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
    java -cp $out Alpha19Test
    if ($LASTEXITCODE -ne 0) { throw 'test failed' }
} finally { Remove-Item -Recurse -Force $out; Pop-Location }
