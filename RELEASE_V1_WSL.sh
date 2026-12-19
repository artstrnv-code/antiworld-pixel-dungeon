#!/usr/bin/env bash
set -euo pipefail

# Build the Linux desktop jpackage image from WSL Ubuntu.
# This script intentionally does not build or sign the Android APK: the
# Android release script uses the Windows SDK and the release keystore.

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if [[ ! -f ./gradlew ]]; then
    echo "Gradle wrapper not found in $SCRIPT_DIR" >&2
    exit 1
fi

if ! command -v java >/dev/null 2>&1; then
    echo "Java is required. Install JDK 21 in WSL Ubuntu before building." >&2
    exit 1
fi

if [[ ! -x ./gradlew ]]; then
    chmod +x ./gradlew
fi

echo '==> Building the Linux jpackage image'
./gradlew --no-daemon --console=plain :desktop:jpackageImage

PACKAGE_DIR="$SCRIPT_DIR/desktop/build/jpackage"
ZIP_PATH="$SCRIPT_DIR/V-1-release-linux-jpackage.zip"

if [[ ! -d "$PACKAGE_DIR" ]]; then
    echo "jpackage output directory not found: $PACKAGE_DIR" >&2
    exit 1
fi

rm -f "$ZIP_PATH"

if command -v zip >/dev/null 2>&1; then
    (cd "$PACKAGE_DIR" && zip -qr "$ZIP_PATH" .)
elif command -v python3 >/dev/null 2>&1; then
    # Keep the script usable on a minimal Ubuntu installation without zip.
    python3 - "$PACKAGE_DIR" "$ZIP_PATH" <<'PY'
import os
import sys
import zipfile

source_dir, output_zip = sys.argv[1:]
with zipfile.ZipFile(output_zip, "w", zipfile.ZIP_DEFLATED) as archive:
    for root, _dirs, files in os.walk(source_dir):
        for name in files:
            path = os.path.join(root, name)
            archive_name = os.path.relpath(path, source_dir)
            info = zipfile.ZipInfo.from_file(path, archive_name)
            with open(path, "rb") as handle:
                archive.writestr(info, handle.read(), compress_type=zipfile.ZIP_DEFLATED)
PY
else
    echo 'Neither zip nor python3 is available to create the archive.' >&2
    exit 1
fi

echo
echo "Linux package: $ZIP_PATH"
ls -lh "$ZIP_PATH"
sha256sum "$ZIP_PATH"
