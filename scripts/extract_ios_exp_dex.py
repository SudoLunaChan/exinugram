#!/usr/bin/env python3
"""Extract and verify the iOS Experience engine DEX embedded in the plugin text."""

import base64
import hashlib
import lzma
import re
import sys
from pathlib import Path

EXPECTED_SHA1 = "3f274b68a04ac894631a518baee0a07f1588d06a"


def extract(plugin_path: Path) -> bytes:
    text = plugin_path.read_text(encoding="utf-8", errors="replace")
    match = re.search(r'^_DEX_DATA\s*=\s*"""(.*?)"""', text, re.M | re.S)
    if not match:
        raise SystemExit("_DEX_DATA not found in plugin file")
    payload = base64.b64decode("".join(match.group(1).split()), validate=True)
    dex = lzma.decompress(payload)
    digest = hashlib.sha1(dex).hexdigest()
    if digest != EXPECTED_SHA1:
        raise SystemExit(f"SHA-1 mismatch: {digest} != {EXPECTED_SHA1}")
    return dex


def main() -> None:
    if len(sys.argv) != 3:
        raise SystemExit(f"usage: {sys.argv[0]} <plugin.txt> <output.dex>")
    dex = extract(Path(sys.argv[1]))
    out = Path(sys.argv[2])
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_bytes(dex)
    print(f"wrote {out} ({len(dex)} bytes), sha1={hashlib.sha1(dex).hexdigest()}")


if __name__ == "__main__":
    main()
