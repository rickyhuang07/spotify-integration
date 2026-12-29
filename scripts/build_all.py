#!/usr/bin/env python3
"""Build and check every configured Minecraft target with JDKs 21 and 25 installed."""
import json
import os
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]


def main():
    subprocess.run([sys.executable, str(ROOT / "scripts/verify_build.py"), "--catalog"], check=True)
    targets = json.loads((ROOT / "gradle/minecraft-versions.json").read_text())
    wrapper = str(ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew"))
    for version in targets:
        print(f"\nBuilding Minecraft {version}", flush=True)
        subprocess.run([wrapper, "build", f"-Pminecraft_version={version}"], cwd=ROOT, check=True)
        subprocess.run([sys.executable, str(ROOT / "scripts/verify_build.py"), version], check=True)
    print("\nAll Minecraft targets built and checked. JARs: build/<version>/libs/")


if __name__ == "__main__":
    main()
