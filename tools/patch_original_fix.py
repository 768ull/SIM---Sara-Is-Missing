#!/usr/bin/env python3
"""Patch the original Sara Is Missing APK after apktool decode.

The script intentionally edits only three game classes:
- Screen: disables the long-press timer and its loading/hold ring.
- Homescreen: keeps app objects registered for game-state compatibility but
  leaves home-screen and dock launchers unattached (not visible or clickable).
- LockScreen: bypasses the in-game slide-to-unlock overlay and attaches the
  original home screen directly to the game's screens group.

Ordinary touch-down/touch-up and click handling are not modified.
"""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1]).resolve()


def replace_exact(path: Path, old: str, new: str, expected: int = 1) -> None:
    data = path.read_text(encoding="utf-8")
    count = data.count(old)
    if count != expected:
        raise SystemExit(f"{path}: expected {expected} matches, found {count}")
    path.write_text(data.replace(old, new), encoding="utf-8")


manifest = root / "AndroidManifest.xml"
replace_exact(
    manifest,
    'package="com.accurve.game23"',
    'package="com.accurve.game23.modificado.nova5"',
)

# Use Android's conventional native-library extraction path for broad OEM
# package-installer compatibility, including the user's Android 14 device.
replace_exact(
    manifest,
    '<application android:allowBackup="true"',
    '<application android:extractNativeLibs="true" android:allowBackup="true"',
)

screen = root / "smali/game23/Screen.smali"
replace_exact(
    screen,
    "    .line 32\n    iput v0, p0, Lgame23/Screen;->tCircleStartInterval:F",
    "    .line 32\n"
    "    const v0, 0x7f7fffff    # Float.MAX_VALUE: disable hold gesture\n"
    "    iput v0, p0, Lgame23/Screen;->tCircleStartInterval:F",
)

# Preserve the internal app references used by game state and scripts, but
# don't attach the launchers (or their icon/label child views) to the UI tree.
home = root / "smali/game23/Homescreen.smali"
replace_exact(
    home,
    "    invoke-virtual {v2}, Lsengine/ui/Clickable;->attach()Lsengine/ui/Clickable;\n\n"
    "    move-result-object v8",
    "    move-object v8, v2",
)
replace_exact(
    home,
    "    invoke-virtual {v1}, Lsengine/ui/Clickable;->attach()Lsengine/ui/Clickable;\n\n"
    "    move-result-object v8",
    "    move-object v8, v1",
)

# Skip the lock-screen target and attach the existing home screen passed as the 'from' entity.
lock = root / "smali/game23/LockScreen.smali"
source = lock.read_text(encoding="utf-8")
start_marker = ".method public show(Lsengine/Entity;Lsengine/Entity;Lsengine/Entity;)V\n"
start = source.find(start_marker)
if start < 0:
    raise SystemExit(f"{lock}: show() method not found")
end_marker = ".end method"
end = source.find(end_marker, start)
if end < 0:
    raise SystemExit(f"{lock}: show() method terminator not found")
end += len(end_marker)

new_method = """.method public show(Lsengine/Entity;Lsengine/Entity;Lsengine/Entity;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Lsengine/Entity",
            "<*>;",
            "Lsengine/Entity",
            "<*>;",
            "Lsengine/Entity",
            "<*>;)V"
        }
    .end annotation

    .prologue
    .line 83
    .local p1, "screen":Lsengine/Entity;, "Lsengine/Entity<*>;"
    .local p2, "target":Lsengine/Entity;, "Lsengine/Entity<*>;"
    .local p3, "from":Lsengine/Entity;, "Lsengine/Entity<*>;"
    iput-object p1, p0, Lgame23/LockScreen;->screen:Lsengine/Entity;
    invoke-virtual {p1, p2}, Lsengine/Entity;->attach(Lsengine/Entity;)V
    return-void
.end method"""
source = source[:start] + new_method + source[end:]
lock.write_text(source, encoding="utf-8")

# The loading handler must continue processing assets, but its startup artwork
# should not be drawn. Grid.complete() still runs and opens the home screen.
loading_menu = root / "smali/sengine/utils/LoadingMenu.smali"
loading_source = loading_menu.read_text(encoding="utf-8")
pattern = re.compile(r"(?ms)^\\.method protected render\\(Lsengine/Universe;FF\\)V\\n.*?^\\.end method")
replacement = (
    ".method protected render(Lsengine/Universe;FF)V\\n"
    "    .locals 0\\n"
    "    # LoadingMenu startup overlay intentionally suppressed; process() remains active.\\n"
    "    return-void\\n"
    ".end method"
)
loading_source, count = pattern.subn(replacement, loading_source)
if count != 1:
    raise SystemExit(f"{loading_menu}: expected one render method, found {count}")
loading_menu.write_text(loading_source, encoding="utf-8")

print("Original Sara Is Missing APK patched successfully.")
