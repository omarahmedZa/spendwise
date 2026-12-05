#!/usr/bin/env python3
"""Generate app/src/main/assets/emoji.tsv from Unicode's emoji-test.txt.

Usage:
  curl -sL https://unicode.org/Public/emoji/16.0/emoji-test.txt -o /tmp/emoji-test.txt
  python3 tools/generate_emoji_catalog.py /tmp/emoji-test.txt
"""
import sys
from pathlib import Path

source = Path(sys.argv[1] if len(sys.argv) > 1 else "/tmp/emoji-test.txt")
out = Path(__file__).resolve().parent.parent / "app/src/main/assets/emoji.tsv"

rows = []
group = ""
seen = set()
for line in source.read_text(encoding="utf-8").splitlines():
    line = line.strip()
    if line.startswith("# group:"):
        group = line.split(":", 1)[1].strip()
        continue
    if not line or line.startswith("#") or "; fully-qualified" not in line:
        continue
    if group == "Component":
        continue
    before, _, comment = line.partition("#")
    codepoints = before.split(";", 1)[0].strip().split()
    if not codepoints:
        continue
    emoji = "".join(chr(int(cp, 16)) for cp in codepoints)
    parts = comment.strip().split()
    # parts[0] is the rendered emoji, parts[1] is the E-version, the rest is the name.
    name = " ".join(parts[2:]).strip()
    if not name or emoji in seen:
        continue
    seen.add(emoji)
    rows.append((emoji, name.replace("\t", " ").replace("\n", " "), group))

with out.open("w", encoding="utf-8", newline="\n") as f:
    for emoji, name, group in rows:
        f.write(f"{emoji}\t{name}\t{group}\n")

print(f"wrote {len(rows)} emoji to {out}")
