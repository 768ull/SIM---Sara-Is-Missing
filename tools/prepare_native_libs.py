#!/usr/bin/env python3
"""Store JNI shared libraries without compression before zipalign/apksigner.

Android can then memory-map the native libraries directly from the APK. The
final zipalign step applies 16 KiB page alignment to these uncompressed files.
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
                info.compress_type = zipfile.ZIP_STORED
                # Remove stale local extra fields; zipalign will add the
                # correct padding for the selected native-library page size.
                info.extra = b""
                native_count += 1
            dst.writestr(info, data, compress_type=info.compress_type)

if native_count == 0:
    destination.unlink(missing_ok=True)
    raise SystemExit("No native .so libraries found in the rebuilt APK")

with zipfile.ZipFile(destination, "r") as check:
    compressed = [
        info.filename
        for info in check.infolist()
        if info.filename.startswith("lib/") and info.filename.endswith(".so")
        and info.compress_type != zipfile.ZIP_STORED
    ]
if compressed:
    destination.unlink(missing_ok=True)
    raise SystemExit("Native libraries are still compressed: " + ", ".join(compressed))

print(f"Prepared {native_count} uncompressed native libraries.")
