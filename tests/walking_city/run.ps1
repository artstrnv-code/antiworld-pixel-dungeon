$ErrorActionPreference='Stop'
$Root=Resolve-Path (Join-Path $PSScriptRoot '..\..')
$J=Join-Path $Root 'core\src\main\java\com\shatteredpixel\shatteredpixeldungeon'
$Out=Join-Path ([System.IO.Path]::GetTempPath()) ('apd-walking-city-'+[Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $Out | Out-Null
try {
  & javac --release 11 -encoding UTF-8 -d $Out (Join-Path $J 'levels\WalkingCityLayout.java') (Join-Path $J 'levels\WalkingCityRules.java') (Join-Path $J 'routes\RouteRegistry.java') (Join-Path $PSScriptRoot 'WalkingCityRulesTest.java')
  if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
  & java -cp $Out WalkingCityRulesTest
  if ($LASTEXITCODE -ne 0) { throw 'Test failed' }
} finally { Remove-Item -Recurse -Force $Out }
