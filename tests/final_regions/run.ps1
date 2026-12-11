$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([System.IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -ItemType Directory $out | Out-Null
try {
$j = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
& javac --release 11 -encoding UTF-8 -d $out "$j/levels/FinalRegionLayout.java" "$j/levels/FinalHazardRules.java" "$j/content/ProphecyCoverageAPI.java" 'tests/final_regions/FinalRegionsTest.java'
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
& java -Xmx256m -cp $out FinalRegionsTest
if ($LASTEXITCODE -ne 0) { throw 'test failed' }
} finally { Remove-Item -Recurse -Force $out; Pop-Location }
