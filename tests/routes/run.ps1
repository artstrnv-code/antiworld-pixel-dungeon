$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([System.IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
New-Item -ItemType Directory $out | Out-Null
try {
    $src = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
    javac --release 11 -Xlint:all -d $out "$src/routes/RouteRegistry.java" "$src/routes/RouteRun.java" "$src/meta/MetaProgress.java" tests/routes/RouteRegistryTest.java
    if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
    java -cp $out RouteRegistryTest
    if ($LASTEXITCODE -ne 0) { throw 'Route tests failed' }
    javac --release 11 -Xlint:all -d $out "$src/content/MirrorRules.java" tests/routes/MirrorRulesTest.java
    if ($LASTEXITCODE -ne 0) { throw 'Mirror javac failed' }
    java -cp $out MirrorRulesTest
    if ($LASTEXITCODE -ne 0) { throw 'Mirror tests failed' }
} finally { Remove-Item -Recurse -Force $out; Pop-Location }
