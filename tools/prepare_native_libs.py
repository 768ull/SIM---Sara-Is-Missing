#!/usr/bin/env python3
"""Compress JNI libraries so Android's package installer extracts them normally.

This pairs with android:extractNativeLibs="true" for broad compatibility with
OEM package installers. APK zip entries are aligned separately with zipalign.
"""
from pathlib import Path
import sys
import zipfile

if len(sys.argv) != 3:
    raise SystemExit("usage: prepare_native_libs.py INPUT.apk OUTPUT.apk")

source = Path(sys.argv[1])
destination = Path(sys.argv[2])
destination.parent.mkdir(parents=True, exist_ok=True)

native_count = 0
with zipfile.ZipFile(source, "r") as src:
    with zipfile.ZipFile(destination, "w", allowZip64=True) as dst:
        dst.comment = src.comment
        for info in src.infolist():
            data = src.read(info)
            if info.filename.startswith("lib/") and info.filename.endswith(".so"):
                info.compress_type = zipfile.ZIP_DEFLATED
                info.extra = b""
                dst.writestr(info, data, compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)
                native_count += 1
            else:
                dst.writestr(info, data, compress_type=info.compress_type)

if native_count == 0:
    destination.unlink(missing_ok=True)
    raise SystemExit("No native .so libraries found in the rebuilt APK")

with zipfile.ZipFile(destination, "r") as check:
    native = [
        info for info in check.infolist()
        if info.filename.startswith("lib/") and info.filename.endswith(".so")
    ]
    uncompressed = [info.filename for info in native if info.compress_type != zipfile.ZIP_DEFLATED]
if uncompressed:
    destination.unlink(missing_ok=True)
    raise SystemExit("Native libraries were not compressed: " + ", ".join(uncompressed))

print(f"Prepared {native_count} compressed native libraries for Android installer extraction.")
