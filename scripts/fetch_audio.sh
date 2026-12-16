#!/usr/bin/env bash
# Fetches the Shiva Panchakshara Stotram chanting used by the app.
#
# The file is NOT committed: it is a recording by Swami Omkarananda (Vedapuri) with no
# licence attached to the archive.org copy. Only run this if you have the right to use
# it, and do not redistribute a build that contains it without permission.
set -euo pipefail

URL="https://archive.org/download/sri-shiva-panchakshara-stotram/Sri%20Shiva%20Panchakshara%20Stotram.mp3"
MD5="fc6cb205388f071bb795289490a4c2f7"

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="$ROOT/app/src/main/assets/audio"
FILE="$DEST/shiva_panchakshara.mp3"

mkdir -p "$DEST"

if [[ -f "$FILE" ]]; then
  echo "already present: $FILE"
else
  echo "downloading the chanting from archive.org ..."
  curl -fL --retry 3 --progress-bar -o "$FILE" "$URL"
fi

echo -n "checking md5 ... "
actual="$(md5sum "$FILE" | cut -d' ' -f1)"
if [[ "$actual" == "$MD5" ]]; then
  echo "ok"
else
  echo "MISMATCH"
  echo "  expected $MD5"
  echo "  got      $actual"
  echo "The upstream file changed, or the download was truncated. Delete it and retry."
  echo "  https://archive.org/details/sri-shiva-panchakshara-stotram"
  exit 1
fi

echo
echo "done: $(du -h "$FILE" | cut -f1) at $FILE"
echo "The player and the line-by-line highlight will now work."
