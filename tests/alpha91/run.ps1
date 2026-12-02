$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../..')
$out = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    $src = 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
    & javac --release 11 -d $out "$src/actors/hero/TaintedRules.java" "$src/content/MirrorRules.java" 'tests/alpha91/Alpha91Test.java'
    if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
    $result = & java -cp $out Alpha91Test
    if ($LASTEXITCODE -ne 0) { throw 'Alpha91Test failed' }
    $result | Write-Host
    if (($result -join "`n") -notmatch '(\d+) pure rule checks passed') { throw 'Missing Alpha91Test count' }
    Write-Host "PASS $($Matches[1]) checks"
} finally { Remove-Item $out -Recurse -Force; Pop-Location }
