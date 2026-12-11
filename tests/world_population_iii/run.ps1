$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$java = Join-Path $root 'core\src\main\java\com\shatteredpixel\shatteredpixeldungeon'
$out = Join-Path ([System.IO.Path]::GetTempPath()) ('apd-wp3-' + [guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $out | Out-Null
try {
    & javac -d $out (Join-Path $java 'actors\mobs\npcs\world\PopulationIIIRules.java') (Join-Path $java 'levels\BonusLayout.java') (Join-Path $PSScriptRoot 'PopulationIIITest.java')
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    & java -cp $out PopulationIIITest
    if ($LASTEXITCODE -ne 0) { throw 'Test failed' }
} finally { Remove-Item -LiteralPath $out -Recurse -Force }
