$ErrorActionPreference='Stop'
$Root=Resolve-Path (Join-Path $PSScriptRoot '..\..')
$J=Join-Path $Root 'core\src\main\java\com\shatteredpixel\shatteredpixeldungeon'
$Out=Join-Path ([System.IO.Path]::GetTempPath()) ('apd-iii-'+[Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $Out | Out-Null
try {
    & javac --release 11 -encoding UTF-8 -d $Out (Join-Path $J 'levels\SkyIslandGraphAPI.java') (Join-Path $J 'levels\ModularWeaponAPI.java') (Join-Path $J 'levels\AncientEncounterRules.java') (Join-Path $J 'routes\RouteRegistry.java') (Join-Path $PSScriptRoot 'ExpansionIII.java')
    if($LASTEXITCODE -ne 0){throw 'javac failed'}
    & java -Xmx256m -cp $Out ExpansionIII
    if($LASTEXITCODE -ne 0){throw 'Tests failed'}
} finally { Remove-Item -Recurse -Force $Out }
