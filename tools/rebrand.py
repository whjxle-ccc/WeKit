#!/usr/bin/env python3
"""Re-apply the WeKit -> kitty rename. Idempotent: safe to run on an already-renamed tree.

Run it after every `git merge upstream/dev`. New upstream files are covered automatically
because the whole tracked tree is rewritten each time.

Deliberately protected (third-party coordinates that must keep their real names):
  dev.ujhhgtg:dexsql / dev.ujhhgtg.dexsql / dev/ujhhgtg/dexsql
  dev.ujhhgtg.reflekt / dev/ujhhgtg/reflekt
"""

from __future__ import annotations

import os
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
os.chdir(ROOT)

PROTECTED = (
    "dev.ujhhgtg:dexsql",
    "dev.ujhhgtg.dexsql",
    "dev/ujhhgtg/dexsql",
    "dev.ujhhgtg.reflekt",
    "dev/ujhhgtg/reflekt",
)

REPLACEMENTS = (
    # JNI 导出名用下划线编码包名（Java_dev_ujhhgtg_wekit_utils_...），必须和源码包一起改，
    # 否则 Java 侧找不到 native 实现（No implementation found ...）。
    ("dev_ujhhgtg_wekit", "dev_kitty_app"),
    ("dev/ujhhgtg/wekit", "dev/kitty/app"),
    ("dev.ujhhgtg.wekit", "dev.kitty.app"),
    ("WeKit", "Kitty"),
    ("WEKIT", "KITTY"),
    ("weKit", "kitty"),
    ("wekit", "kitty"),
)

SKIP_DIRS = {".git", "build", "target", ".gradle", ".venv", "node_modules", ".idea", "third_party"}


def convert(text: str) -> str:
    for index, token in enumerate(PROTECTED):
        text = text.replace(token, f"\x00P{index}\x00")
    for source, target in REPLACEMENTS:
        text = text.replace(source, target)
    for index, token in enumerate(PROTECTED):
        text = text.replace(f"\x00P{index}\x00", token)
    return text.replace("author=ujhhgtg", "author=kitty")


def tracked_files() -> list[str]:
    raw = subprocess.check_output(["git", "ls-files", "-z"]).decode()
    return [name for name in raw.split("\0") if name]


def rename_paths(files: list[str]) -> int:
    moved = 0
    # Shallow first so a renamed parent carries its children with it.
    for path in sorted((f for f in files if convert(f) != f), key=lambda p: (p.count("/"), len(p))):
        target = convert(path)
        if not os.path.exists(path) or os.path.exists(target):
            continue
        os.makedirs(os.path.dirname(target) or ".", exist_ok=True)
        os.rename(path, target)
        moved += 1
    return moved


def rewrite_contents(files: list[str]) -> int:
    changed = 0
    for path in files:
        if not os.path.isfile(path):
            continue
        data = Path(path).read_bytes()
        if b"\0" in data[:8000]:
            continue
        try:
            text = data.decode("utf-8")
        except UnicodeDecodeError:
            continue
        converted = convert(text)
        if converted != text:
            Path(path).write_text(converted, encoding="utf-8", newline="")
            changed += 1
    return changed


def main() -> int:
    files = tracked_files()
    moved = rename_paths(files)
    files = tracked_files()  # paths moved above are now staged as new names
    rewritten = rewrite_contents(files)
    leftover = subprocess.run(
        ["grep", "-rIl", "-e", "wekit", "-e", "WeKit", "-e", "WEKIT", "-e", "weKit",
         "--exclude-dir=.git", "--exclude-dir=build", "--exclude-dir=target",
         "--exclude-dir=third_party", "--exclude-dir=.gradle", "--exclude-dir=.venv",
         "--exclude-dir=tools", "."],
        capture_output=True, text=True,
    ).stdout.strip()
    print(f"rebrand: {moved} paths renamed, {rewritten} files rewritten")
    if leftover:
        print("still containing 'wekit' (check manually):")
        for line in leftover.splitlines()[:20]:
            print("  " + line)
    return 0


if __name__ == "__main__":
    sys.exit(main())
