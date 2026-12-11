$ErrorActionPreference = 'Stop'
$root = (Resolve-Path "$PSScriptRoot\..\..").Path
$src = Join-Path $root 'core\src\main\java\com\shatteredpixel\shatteredpixeldungeon'
$out = Join-Path ([System.IO.Path]::GetTempPath()) ('apd-ancient-tests-' + [guid]::NewGuid())
New-Item -ItemType Directory -Path $out | Out-Null
try {
  & javac -encoding UTF-8 -d $out "$src\levels\AncientSewerLayout.java" "$src\levels\AncientGeometry.java" "$src\levels\ChallengeShopAnnex.java" "$src\challenge\ChallengeShopRules.java" "$PSScriptRoot\AncientRulesTest.java"
  if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed' }
  & java -cp $out AncientRulesTest
  if ($LASTEXITCODE -ne 0) { throw 'Tests failed' }
} finally { Remove-Item -Recurse -Force $out }
