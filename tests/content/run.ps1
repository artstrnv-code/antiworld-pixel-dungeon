$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([System.IO.Path]::GetTempPath()) ('spd-content-' + [guid]::NewGuid())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    $src = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content'
    javac --release 11 -Xlint:all -d $out "$src/ContentRegistry.java" "$src/ContentRun.java" "$src/../utils/ExtendedSeed.java" "$src/AlphaBalance.java" 'tests/content/ContentCoreTest.java'
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    java -cp $out ContentCoreTest
    if ($LASTEXITCODE -ne 0) { throw 'Test failed' }
    $fixtures = @(Get-ChildItem 'tests/content/fixtures' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
    javac --release 11 -Xlint:all -cp $out -d $out "$src/../routes/RouteRegistry.java" "$src/../routes/RouteRun.java" "$src/ContentGame.java" "$src/MirrorRules.java" "$src/DefiledShardLoot.java" @fixtures 'tests/content/ContentAdapterTest.java'
    if ($LASTEXITCODE -ne 0) { throw 'Adapter compilation failed' }
    java -cp $out ContentAdapterTest
    if ($LASTEXITCODE -ne 0) { throw 'Adapter test failed' }
} finally { Remove-Item -Recurse -Force $out -ErrorAction SilentlyContinue; Pop-Location }
