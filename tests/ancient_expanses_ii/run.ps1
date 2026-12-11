$ErrorActionPreference = 'Stop'
$Root = Resolve-Path (Join-Path $PSScriptRoot '..\..')
$JavaDir = Join-Path $Root 'core\src\main\java\com\shatteredpixel\shatteredpixeldungeon\levels'
$Output = Join-Path ([System.IO.Path]::GetTempPath()) ('apd-ancient-ii-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $Output | Out-Null
try {
  & javac -encoding UTF-8 -d $Output (Join-Path $JavaDir 'RoomGraphAPI.java') (Join-Path $JavaDir 'AncientEncounterRules.java') (Join-Path $PSScriptRoot 'AncientExpansionRulesTest.java')
  if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
  & java -cp $Output AncientExpansionRulesTest
  if ($LASTEXITCODE -ne 0) { throw 'Tests failed' }
} finally { Remove-Item -Recurse -Force $Output }
