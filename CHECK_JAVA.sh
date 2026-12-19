#!/bin/sh
# APD pre-release Java verification. Requires a JDK (11+) and Python 3.
# 0 = compilation succeeded; 1 = error; 2 = verification incomplete.
set -eu
cd "$(dirname "$0")"
for tool in java javac python3; do
    command -v "$tool" >/dev/null 2>&1 || { echo "Missing tool: $tool" >&2; exit 2; }
done
python3 tools/check_ragnarok_locales.py
sh tests/routes/run.sh
bash tests/robots/run.sh
sh tests/jpm2/robot_parts.sh
# Independent numerical regression test, even when game dependencies are unavailable.
rule_test_dir=$(mktemp -d)
trap 'rm -rf "$rule_test_dir"' EXIT HUP INT TERM
javac --release 11 -d "$rule_test_dir" \
    core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/difficulty/RagnarokUpgradeRules.java \
    tests/difficulty/RagnarokUpgradeRulesTest.java \
    core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/MinerRewardRules.java \
    tests/difficulty/MinerRewardRulesTest.java \
    core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/BetrayerRules.java \
    tests/difficulty/BetrayerRulesTest.java \
    core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/RewardClassId.java \
    core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/meta/MetaProgress.java \
    tests/v7_rewards/RewardClassIdTest.java \
    core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/ArchaeologistRules.java \
    tests/archaeology/ArchaeologistRulesTest.java
java -cp "$rule_test_dir" RagnarokUpgradeRulesTest
java -cp "$rule_test_dir" MinerRewardRulesTest
java -cp "$rule_test_dir" BetrayerRulesTest
java -cp "$rule_test_dir" RewardClassIdTest
java -cp "$rule_test_dir" ArchaeologistRulesTest
rm -rf "$rule_test_dir"
trap - EXIT HUP INT TERM
exec python3 - "$@" <<'PY'
import argparse
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile

parser = argparse.ArgumentParser(description='Check APD Java before packaging.')
parser.add_argument('--mode', choices=('both', 'dev', 'release'), default='both')
parser.add_argument('--gradle', action='store_true', help='Use real Gradle desktop compilation (may download dependencies).')
parser.add_argument('--log-dir', default='build/java-check')
args = parser.parse_args()
root = Path.cwd()
logs = Path(args.log_dir).resolve()
logs.mkdir(parents=True, exist_ok=True)
if not (root / 'core/build.gradle').is_file():
    sys.exit('Run CHECK_JAVA.sh from an APD project.')
modes = ('release', 'dev') if args.mode == 'both' else (args.mode,)

# Gradle is authoritative, including desktop, when it is available.
if args.gradle:
    failed = False
    for mode in modes:
        log = logs / (mode + '-gradle.log')
        cmd = ['sh', 'gradlew', ':desktop:compileJava', '--console=plain',
               '--no-daemon', '--rerun-tasks', '-PapdDev=' + str(mode == 'dev').lower()]
        print('[Gradle]', mode, flush=True)
        with log.open('w') as out:
            result = subprocess.run(cmd, stdout=out, stderr=subprocess.STDOUT)
        print(f'  exit={result.returncode}; {log}', flush=True)
        failed |= result.returncode != 0
    if not failed:
        print('PASS: Gradle compilation completed for requested modes. Runtime not tested.')
        sys.exit(0)
    print('Gradle did not pass; continuing with independent javac check.', flush=True)
else:
    failed = False

# Reuse existing dependency JARs, without downloading anything.
# Explicit classpath can be supplied using APD_CHECK_CLASSPATH.
cp = os.environ.get('APD_CHECK_CLASSPATH', '')
if not cp:
    gradle_home = Path(os.environ.get('GRADLE_USER_HOME', Path.home() / '.gradle'))
    cache = gradle_home / 'caches/modules-2/files-2.1'
    config = (root / 'build.gradle').read_text(encoding='utf-8')
    def version(name):
        match = re.search(r"\b" + name + r"\s*=\s*['\"]([^'\"]+)", config)
        return match.group(1) if match else ''
    artifacts = [('com.badlogicgames.gdx', 'gdx', version('gdxVersion')),
                 ('com.badlogicgames.gdx', 'gdx-freetype', version('gdxVersion')),
                 ('com.badlogicgames.gdx-controllers', 'gdx-controllers-core', version('gdxControllersVersion')),
                 ('org.json', 'json', '20170516')]
    jars = []
    for group, artifact, ver in artifacts:
        jars.extend(sorted((cache / group / artifact / ver).glob(f'*/{artifact}-{ver}.jar')))
    # libGDX's loader is a transitive dependency, with its own version.
    loader = sorted((cache / 'com.badlogicgames.gdx/gdx-jnigen-loader').glob('*/*/gdx-jnigen-loader-*.jar'))
    loader = [p for p in loader if not p.name.endswith(('-sources.jar', '-javadoc.jar'))]
    if loader:
        jars.append(max(loader, key=lambda p: p.stat().st_mtime))
    cp = os.pathsep.join(map(str, jars))
print('Dependency classpath:', cp or '(no cached JARs)', flush=True)

# Separate release/dev source sets: never put both implementations in one compilation.
base_dirs = ['core/src/main/java', 'SPD-classes/src/main/java', 'services/src/main/java']
all_status = []
for mode in modes:
    paths = sorted(p for directory in base_dirs + [f'core/src/{mode}/java']
                   for p in (root / directory).rglob('*.java'))
    if not paths:
        print('ERROR: no Java sources found.'); sys.exit(2)
    known = {p.stem for p in paths}
    log = logs / (mode + '-javac.log')
    print(f'[javac] {mode}: {len(paths)} Java sources', flush=True)
    with tempfile.TemporaryDirectory(prefix='apd-java-check-') as temp:
        temp = Path(temp)
        (temp / 'classes').mkdir()
        source_list = temp / 'sources.txt'
        source_list.write_text('\n'.join('"' + p.as_posix().replace('"', '\\"') + '"' for p in paths), encoding='utf-8')
        cmd = ['javac', '-J-Duser.language=en', '-J-Duser.country=US', '--release', '11',
               '-encoding', 'UTF-8', '-proc:none', '-Xmaxerrs', '10000',
               '-classpath', cp or str(temp / 'classes'), '-d', str(temp / 'classes'), '@' + str(source_list)]
        with log.open('w') as out:
            result = subprocess.run(cmd, stdout=out, stderr=subprocess.STDOUT)
    if result.returncode == 0:
        print('  PASS: core, engine and base services compiled.', flush=True)
        all_status.append(0)
        continue

    # Without external libraries javac still reports many missing project imports.
    # Extract useful diagnostics but keep the entire original compiler log.
    # Do not call an incomplete compilation a successful build.
    text = log.read_text(encoding='utf-8', errors='replace')
    headers = list(re.finditer(r'^(.+?\.java):(\d+): error: (.+)$', text, re.M))
    missing_external = False
    suspicious = []
    for i, match in enumerate(headers):
        path, line, message = match.groups()
        block = text[match.start():headers[i+1].start() if i+1 < len(headers) else len(text)]
        source = Path(path).read_text(encoding='utf-8', errors='replace') if Path(path).is_file() else ''
        package = re.search(r'package ([\w.]+) does not exist', message)
        if package and package[1].startswith(('com.badlogic.gdx', 'org.json')):
            missing_external = True
        symbol = re.search(r'^\s*symbol:\s+(?:class|variable)\s+(\w+)\s*$', block, re.M)
        if symbol and symbol[1] in known:
            name = symbol[1]
            # Avoid collisions like GDX Texture vs APD Texture.
            external_import = re.search(r'^\s*import\s+(?:static\s+)?(?:com\.badlogic\.gdx|org\.json)\.[\w.]*\.' + re.escape(name) + r'\s*;', source, re.M)
            if not external_import:
                suspicious.append(f'{path}:{line}: unresolved project symbol {name}')
        if package and package[1].startswith(('com.shatteredpixel.', 'com.watabou.')):
            suspicious.append(f'{path}:{line}: {message}')
        if message in ("';' expected", 'illegal start of expression', 'illegal start of type', 'reached end of file while parsing', 'not a statement', 'unclosed string literal', 'unclosed comment', 'class, interface, or enum expected'):
            suspicious.append(f'{path}:{line}: {message}')
    for problem in dict.fromkeys(suspicious):
        print('  ERROR:', problem)
    if missing_external:
        print(f'  INCOMPLETE: external dependencies missing; {len(headers)} compiler diagnostics.')
        print('  Full log:', log, flush=True)
        all_status.append(1 if suspicious else 2)
    else:
        print('  FAIL: javac returned', result.returncode)
        print('\n'.join(text.splitlines()[:40]))
        print('  Full log:', log, flush=True)
        all_status.append(1)

# If Gradle failed, a narrower javac check must not overwrite that result.
status = 1 if 1 in all_status else 2 if 2 in all_status or failed else 0
print({0: 'PASS: requested core source sets compiled. Desktop/runtime not tested.',
       1: 'FAIL: investigate compiler diagnostics before packaging.',
       2: 'INCOMPLETE: no full compilation confirmed. Do not report a successful build.'}[status])
sys.exit(status)
PY
