$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    $src = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
    & javac --release 11 -d $out "$src/actors/hero/TaintedMageRules.java" 'tests/alpha92/Alpha92Test.java' 'tests/alpha92/AlchemyLifecycleTest.java' 'tests/alpha92/InventoryStartTest.java' 'tests/alpha92/UnstableBloodTest.java'
    if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
    & java -cp $out Alpha92Test
    if ($LASTEXITCODE -ne 0) { throw 'Alpha92Test failed' }
    & java -cp $out AlchemyLifecycleTest
    if ($LASTEXITCODE -ne 0) { throw 'AlchemyLifecycleTest failed' }
    & java -cp $out InventoryStartTest
    if ($LASTEXITCODE -ne 0) { throw 'InventoryStartTest failed' }
    & java -cp $out UnstableBloodTest
    if ($LASTEXITCODE -ne 0) { throw 'UnstableBloodTest failed' }
} finally { Remove-Item $out -Recurse -Force; Pop-Location }
