$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([System.IO.Path]::GetTempPath()) ('spd-meta-' + [guid]::NewGuid())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    javac --release 11 -Xlint:all -d $out 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/meta/MetaProgress.java' 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/meta/BossMilestones.java' 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/meta/HardRewardRules.java' 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/GreatRecipeMatch.java' 'tests/meta/HardRewardRulesTest.java' 'tests/meta/BossMilestonesTest.java' 'tests/meta/MetaProgressTest.java'
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $out MetaProgressTest
    if ($LASTEXITCODE -ne 0) { throw 'Test failed' }
    java -cp $out BossMilestonesTest
    if ($LASTEXITCODE -ne 0) { throw 'Milestone test failed' }
    java -cp $out HardRewardRulesTest
    if ($LASTEXITCODE -ne 0) { throw 'Hard rewards test failed' }
} finally { Remove-Item -Recurse -Force $out -ErrorAction SilentlyContinue; Pop-Location }
