$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([System.IO.Path]::GetTempPath()) ('apd-keys-' + [guid]::NewGuid())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    $src = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/items/keys'
    javac --release 11 -Xlint:all -d $out "$src/KeyFloor.java" "$src/KeyLockTracker.java" 'tests/keys/KeyFloorTest.java'
    if ($LASTEXITCODE -ne 0) { throw 'Key test compilation failed' }
    java -cp $out KeyFloorTest
    if ($LASTEXITCODE -ne 0) { throw 'Key test failed' }
} finally { Remove-Item -Recurse -Force $out -ErrorAction SilentlyContinue; Pop-Location }
