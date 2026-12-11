#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
python3 tests/languages/test_language.py
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
python3 - "$TMP/prophecy.txt" <<'PY'
import json,sys
from pathlib import Path
records=json.loads(Path('core/src/main/assets/apd/prophecy_records.json').read_text(encoding='utf8'))
Path(sys.argv[1]).write_text('\n'.join(' '.join(r['text'].split()) for r in records[:36]),encoding='utf8')
PY
javac --release 11 -encoding UTF-8 -d "$TMP" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/AncientLexicon.java tests/languages/AncientLexiconTest.java
java -Xmx1g -cp "$TMP" AncientLexiconTest core/src/main/assets/apd/language "$TMP/prophecy.txt"
