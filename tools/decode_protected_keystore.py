#!/usr/bin/env python3
"""Decode the existing GitHub secret; never print encoded or decoded material."""
import base64
import binascii
import os
import pathlib
import sys

if len(sys.argv) != 2:
    raise SystemExit("Usage: decode_protected_keystore.py DESTINATION")

# A wrapped Base64 file may have Windows CRLF or an initial UTF-8 BOM. Apart
# from those formatting characters, require strict standard Base64.
raw = sys.stdin.buffer.read(65_537)
if len(raw) > 65_536:
    raise SystemExit("The protected signing secret is too large.")
try:
    decoded = base64.b64decode(b"".join(raw.removeprefix(b"\xef\xbb\xbf").split()), validate=True)
except (binascii.Error, ValueError):
    raise SystemExit("The protected NYX signing secret is not valid Base64.") from None
if not decoded:
    raise SystemExit("The protected NYX signing secret does not contain a keystore.")
path = pathlib.Path(sys.argv[1])
with os.fdopen(os.open(path, os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600), "wb") as stream:
    stream.write(decoded)
