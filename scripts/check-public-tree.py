#!/usr/bin/env python3
"""Check tracked working-tree files for common accidental publication hazards."""
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
BLOCKED_DIRS = {".gradle", ".kotlin", ".idea", "build", "work", "evidence", "private", "signing", "captures"}
BLOCKED_SUFFIXES = {".apk", ".aab", ".jks", ".keystore", ".p12", ".pfx", ".key", ".log", ".mp4", ".mov", ".webm"}
PATTERNS = {
    "private key": re.compile(r"-----BEGIN (?:[A-Z0-9 ]+ )?PRIVATE KEY-----"),
    "GitHub token": re.compile(r"\b(?:gh[pousr]_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{30,})\b"),
    "AWS access key": re.compile(r"\b(?:AKIA|ASIA)[A-Z0-9]{16}\b"),
    "personal Windows path": re.compile(r"[A-Za-z]:[/\\]Users[/\\]", re.I),
    "personal Unix path": re.compile(r"/(?:Users|home)/[A-Za-z0-9_.-]+/"),
    "private LAN endpoint": re.compile(r"\b(?:10\.\d{1,3}\.\d{1,3}\.\d{1,3}|192\.168\.\d{1,3}\.\d{1,3})(?::\d+)?\b"),
}

def main():
    names = subprocess.check_output(["git", "ls-files", "-z"], cwd=ROOT).decode().split("\0")
    failures = []
    checked = 0
    for name in filter(None, names):
        file = pathlib.PurePosixPath(name)
        if any(part in BLOCKED_DIRS for part in file.parts) or file.suffix.lower() in BLOCKED_SUFFIXES:
            failures.append((name, "non-source/private artifact"))
            continue
        if file.name == "local.properties" or file.name.startswith(".env"):
            failures.append((name, "local configuration"))
            continue
        data = (ROOT / name).read_bytes()
        checked += 1
        if name == "gradle/wrapper/gradle-wrapper.jar":
            continue  # Verified by Gradle's wrapper validation in CI.
        try:
            text = data.decode("utf-8")
        except UnicodeDecodeError:
            if file.suffix.lower() not in {".png", ".jpg", ".webp"} or not name.startswith("docs/images/"):
                failures.append((name, "unexpected binary"))
            continue
        for label, pattern in PATTERNS.items():
            if pattern.search(text):
                failures.append((name, label))  # Never echo a possible secret value.
    for name, label in failures:
        print(f"FAIL {name}: {label}", file=sys.stderr)
    if failures:
        return 1
    print(f"Publication check passed for {checked} tracked files. Manual review is still required.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
