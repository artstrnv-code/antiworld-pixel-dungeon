$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$src = Join-Path $root 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
$tmp = Join-Path ([System.IO.Path]::GetTempPath()) ('apd-challenges-' + [Guid]::NewGuid())
New-Item -ItemType Directory -Path $tmp | Out-Null
try {
    & javac -encoding UTF-8 -d $tmp (Join-Path $src 'challenge/ChallengeRules.java') (Join-Path $src 'levels/ChestDependencyGenerator.java') (Join-Path $PSScriptRoot 'ChallengeOverhaulTest.java')
    if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
    & java -cp $tmp ChallengeOverhaulTest
    if ($LASTEXITCODE -ne 0) { throw 'challenge tests failed' }
} finally { Remove-Item -Recurse -Force $tmp }
