#!/usr/bin/env bash
# Bumps version.properties and prints the new version name.
#   scripts/bump_version.sh patch   2.1.3 -> 2.1.4  (every push to develop)
#   scripts/bump_version.sh minor   2.1.4 -> 2.2.0  (weekly release to master)
#   scripts/bump_version.sh major   2.2.0 -> 3.0.0
# VERSION_CODE always goes up by one, so every APK can be installed over the previous one.
set -euo pipefail

FILE="$(cd "$(dirname "$0")/.." && pwd)/version.properties"
PART="${1:?usage: bump_version.sh patch|minor|major}"

read_prop() { grep "^$1=" "$FILE" | cut -d= -f2 | tr -d '\r[:space:]'; }

NAME="$(read_prop VERSION_NAME)"
CODE="$(read_prop VERSION_CODE)"
IFS=. read -r MAJOR MINOR PATCH <<< "$NAME"

case "$PART" in
  patch) PATCH=$((PATCH + 1)) ;;
  minor) MINOR=$((MINOR + 1)); PATCH=0 ;;
  major) MAJOR=$((MAJOR + 1)); MINOR=0; PATCH=0 ;;
  *) echo "unknown version part: $PART" >&2; exit 1 ;;
esac

NEW_NAME="$MAJOR.$MINOR.$PATCH"
NEW_CODE=$((CODE + 1))

cat > "$FILE" <<PROPS
# App version, read by app/build.gradle.kts.
# Bumped automatically by CI (scripts/bump_version.sh); avoid editing by hand.
VERSION_NAME=$NEW_NAME
VERSION_CODE=$NEW_CODE
PROPS

echo "$NEW_NAME"
