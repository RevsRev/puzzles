#!/usr/bin/env bash
set -euo pipefail

# Usage: ./aoc-pull.sh [year day]
# Defaults to today's year/day. Downloads the puzzle input and generates a Java
# boilerplate class for it (never overwrites an existing one).
# The session cookie is read from $AOC_SESSION if set, otherwise pulled
# straight from your Firefox profile (needs sqlite3).

cd "$(dirname "$0")"

# Puzzles unlock at midnight US Eastern, so use that timezone for "today"
# (set AOC_TZ=local to use plain system time instead).
TZ_NAME="${AOC_TZ:-America/New_York}"

if [[ $# -eq 2 ]]; then
  YEAR="$1"
  DAY=$((10#$2))
elif [[ $# -eq 0 ]]; then
  if [[ "$TZ_NAME" == "local" ]]; then
    MONTH=$(date +%m); YEAR=$(date +%Y); DAY=$((10#$(date +%d)))
  else
    MONTH=$(TZ="$TZ_NAME" date +%m)
    YEAR=$(TZ="$TZ_NAME" date +%Y)
    DAY=$((10#$(TZ="$TZ_NAME" date +%d)))
  fi
  if [[ "$MONTH" != "12" ]]; then
    echo "It's not December, so there's no 'latest' puzzle. Pass year and day: $0 2026 1" >&2
    exit 1
  fi
else
  echo "Usage: $0 [year day]" >&2
  exit 1
fi

if (( DAY < 1 || DAY > 25 )); then
  echo "Day $DAY is out of range (1-25)." >&2
  exit 1
fi

# --- Session cookie -------------------------------------------------------

get_firefox_session() {
  command -v sqlite3 >/dev/null || { echo "sqlite3 not installed" >&2; return 1; }

  # Candidate Firefox profile roots (macOS, Linux, Snap, Flatpak)
  local roots=(
    "$HOME/Library/Application Support/Firefox/Profiles"
    "$HOME/.mozilla/firefox"
    "$HOME/snap/firefox/common/.mozilla/firefox"
    "$HOME/.var/app/org.mozilla.firefox/.mozilla/firefox"
  )

  # Most recently modified cookies.sqlite wins
  local db="" root f
  for root in "${roots[@]}"; do
    [[ -d "$root" ]] || continue
    while IFS= read -r f; do
      if [[ -z "$db" || "$f" -nt "$db" ]]; then db="$f"; fi
    done < <(find "$root" -maxdepth 2 -name cookies.sqlite 2>/dev/null)
  done
  [[ -n "$db" ]] || { echo "Couldn't find Firefox's cookies.sqlite" >&2; return 1; }

  # Firefox locks the DB while running, so query a copy (plus the WAL file,
  # which holds recent writes)
  local tmpdir
  tmpdir="$(mktemp -d)"
  cp "$db" "$tmpdir/cookies.sqlite"
  [[ -f "${db}-wal" ]] && cp "${db}-wal" "$tmpdir/cookies.sqlite-wal"

  sqlite3 "$tmpdir/cookies.sqlite" \
    "SELECT value FROM moz_cookies
     WHERE host LIKE '%adventofcode.com' AND name = 'session'
     ORDER BY lastAccessed DESC LIMIT 1;"
  rm -rf "$tmpdir"
}

SESSION="${AOC_SESSION:-}"
if [[ -z "$SESSION" ]]; then
  SESSION="$(get_firefox_session || true)"
fi
if [[ -z "$SESSION" ]]; then
  echo "No session cookie found. Log in to adventofcode.com in Firefox, or set AOC_SESSION." >&2
  exit 1
fi

# --- Fetch ----------------------------------------------------------------

DAY_PAD=$(printf "%02d" "$DAY")
OUT_DIR="problems/aoc/y${YEAR}"
OUT_FILE="${OUT_DIR}/D${DAY_PAD}.txt"
URL="https://adventofcode.com/${YEAR}/day/${DAY}/input"

mkdir -p "$OUT_DIR"

TMP="$(mktemp)"
trap 'rm -f "$TMP"' EXIT

echo "Fetching ${YEAR} day ${DAY} -> ${OUT_FILE}"
curl --fail --silent --show-error \
  --cookie "session=${SESSION}" \
  --user-agent "aoc-pull.sh (personal input fetch script)" \
  --output "$TMP" \
  "$URL"

mv "$TMP" "$OUT_FILE"
echo "Saved $(wc -l < "$OUT_FILE") lines to ${OUT_FILE}"

# --- Java boilerplate -----------------------------------------------------

JAVA_DIR="aoc/src/main/java/com/rev/puzzles/aoc/problems/y${YEAR}"
JAVA_FILE="${JAVA_DIR}/D${DAY_PAD}.java"

if [[ -e "$JAVA_FILE" ]]; then
  echo "Skipping ${JAVA_FILE} (already exists)"
else
  mkdir -p "$JAVA_DIR"
  cat > "$JAVA_FILE" <<EOF
package com.rev.puzzles.aoc.problems.y${YEAR};

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;

import java.util.List;

public final class D${DAY_PAD} {

    @AocProblemI(year = ${YEAR}, day = ${DAY}, part = 1)
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        return 0L;
    }

    @AocProblemI(year = ${YEAR}, day = ${DAY}, part = 2)
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        return 0L;
    }
}
EOF
  echo "Created ${JAVA_FILE}"
fi