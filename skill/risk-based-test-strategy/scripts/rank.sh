#!/bin/sh
# Lite risk ranking: rules SK093-R01, SK093-R03, SK093-R06. Reads only the given file.
if [ "$#" -ne 1 ]; then
  echo "usage: rank.sh <modules.csv>" >&2
  exit 2
fi
file=$1
if [ ! -f "$file" ] || [ ! -r "$file" ]; then
  echo "cannot read $file" >&2
  exit 2
fi
awk -v file="$file" -f "$(dirname "$0")/rank.awk" "$file"
