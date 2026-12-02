$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([System.IO.Path]::GetTempPath()) ('apd-bosses-' + [guid]::NewGuid())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    $src = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
    javac --release 11 -Xlint:all -d $out "$src/bosses/BossPhases.java" "$src/bosses/TelegraphedAttack.java" "$src/meta/MetaProgress.java" 'tests/bosses/BossMechanicsTest.java' "$src/bosses/RicochetPath.java" "$src/levels/RatCityLayout.java" "$src/routes/RouteRegistry.java" "$src/routes/RouteRun.java" "$src/routes/RatCityTopology.java" 'tests/bosses/RatCityMechanicsTest.java' "$src/levels/RegionRooms.java" "$src/levels/RatCityRules.java" 'tests/bosses/RatCityTownRulesTest.java' "$src/levels/FrozenRules.java" tests/bosses/FrozenRulesTest.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $out BossMechanicsTest
    if ($LASTEXITCODE -ne 0) { throw 'Test failed' }
    java -cp $out RatCityMechanicsTest
    if ($LASTEXITCODE -ne 0) { throw 'Rat City test failed' }
    java -cp $out RatCityTownRulesTest
    if ($LASTEXITCODE -ne 0) { throw 'Rat City town rule test failed' }
    java -cp $out FrozenRulesTest
    if ($LASTEXITCODE -ne 0) { throw 'Frozen rules test failed' }
    javac --release 11 -cp $out -d $out "$src/levels/GehennaBalance.java" tests/bosses/GehennaBalanceTest.java
    if ($LASTEXITCODE -ne 0) { throw 'Gehenna rules compilation failed' }
    java -cp $out GehennaBalanceTest
    if ($LASTEXITCODE -ne 0) { throw 'Gehenna rules test failed' }
} finally { Remove-Item -Recurse -Force $out -ErrorAction SilentlyContinue; Pop-Location }
