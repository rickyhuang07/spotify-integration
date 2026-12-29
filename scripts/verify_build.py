#!/usr/bin/env python3
"""Check target selection and release metadata for obfuscated and official Minecraft builds."""
import argparse
import json
from pathlib import Path
import re
import zipfile

ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "gradle/minecraft-versions.json"
ADAPTER_CLASSES = {"GuiMatrices", "GuiTextures", "AlbumTextures", "HudBridge", "InputScreen", "KeyBindings"}


def require(condition, message):
    if not condition:
        raise SystemExit(message)


def verify_catalog(targets):
    expected = {"26.1.1", "1.21", *(f"1.21.{patch}" for patch in range(1, 12))}
    require(set(targets) == expected, "The catalog must cover 26.1.1 and every release from 1.21 through 1.21.11.")
    for version, target in targets.items():
        require(bool(target.get("modmenu")), f"Missing optional Mod Menu API version for {version}")
        if target.get("namespace") == "official":
            require("yarn" not in target, f"Unobfuscated Minecraft {version} must not use Yarn mappings")
            require(target["java"] == 25, f"Minecraft {version} requires Java 25")
        else:
            require(target["yarn"].startswith(version + "+build."), f"Wrong Yarn version for {version}")
        require(target["api"].endswith("+" + version), f"Wrong Fabric API version for {version}")
        classes = []
        for adapter in target["adapters"]:
            sources = list((ROOT / f"src/compat/{adapter}/java").rglob("*.java"))
            require(sources, f"Missing adapter sources: {version}/{adapter}")
            classes.extend(source.stem for source in sources)
        require(len(classes) == len(ADAPTER_CLASSES) and set(classes) == ADAPTER_CLASSES,
                f"Missing or duplicate compatibility classes for {version}: {classes}")
        source_dirs = [ROOT / "src/shared/java",
                       ROOT / ("src/minecraft26/java" if target.get("namespace") == "official" else "src/main/java")]
        source_dirs.extend(ROOT / f"src/compat/{adapter}/java" for adapter in target["adapters"])
        names = []
        for source_dir in source_dirs:
            names.extend(path.relative_to(source_dir).as_posix() for path in source_dir.rglob("*.java"))
        require(len(names) == len(set(names)), f"Duplicate production classes for {version}")
        require("dev/spotifyintegration/SpotifyIntegration.java" in names, f"Missing client entrypoint for {version}")
    print(f"Verified adapter selection for all {len(targets)} Minecraft releases.")


def verify_jar(version, targets, jar_path=None):
    require(version in targets, f"Unknown Minecraft version: {version}")
    if jar_path is None:
        candidates = [p for p in (ROOT / f"build/{version}/libs").glob("*.jar")
                      if not p.name.endswith(("-sources.jar", "-dev.jar"))]
        require(len(candidates) == 1, f"Expected one release JAR for {version}, found {len(candidates)}")
        jar_path = candidates[0]
    with zipfile.ZipFile(jar_path) as jar:
        require(jar.testzip() is None, "Corrupt release ZIP")
        metadata = json.loads(jar.read("fabric.mod.json"))
        require(metadata["id"] == "spotify_integration", "Wrong mod ID")
        require(metadata["environment"] == "client", "The mod must remain client-only")
        require(metadata["depends"]["minecraft"] == version, "JAR allows an incorrect Minecraft version")
        require(metadata["version"].endswith("+mc" + version), "Mod version is missing its Minecraft target")
        require(metadata["depends"]["fabricloader"] == ">=" + targets[version]["loader"],
                "Wrong minimum Fabric Loader version")
        require(metadata["depends"]["java"] == ">=" + str(targets[version].get("java", 21)),
                "Wrong minimum Java version")
        require("fabric-api" in metadata["depends"], "Missing Fabric API dependency")
        require(metadata["entrypoints"]["client"] == ["dev.spotifyintegration.SpotifyIntegration"],
                "Incorrect client entrypoint")
        require(metadata["entrypoints"].get("modmenu") == ["dev.spotifyintegration.compat.ModMenuIntegration"],
                "Missing Mod Menu config entrypoint")
        require("dev/spotifyintegration/compat/ModMenuIntegration.class" in jar.namelist(),
                "Missing Mod Menu config factory")
        require("modmenu" not in metadata["depends"], "Mod Menu must remain optional")
        require(not any(name.startswith("com/terraformersmc/modmenu/") for name in jar.namelist()),
                "Mod Menu API must not be bundled in the release")
        for name in ADAPTER_CLASSES:
            require(f"dev/spotifyintegration/compat/{name}.class" in jar.namelist(), f"Missing adapter: {name}")
        for name in jar.namelist():
            if name.startswith("dev/spotifyintegration/") and name.endswith(".class"):
                bytecode = jar.read(name)
                require(int.from_bytes(bytecode[6:8], "big") == targets[version].get("java", 21) + 44,
                        f"Incorrect Java bytecode version in {name}")
                if targets[version].get("namespace") == "official":
                    require(not re.search(rb"net/minecraft/class_\d+", bytecode),
                            f"Intermediary Minecraft reference in {name}")
        entrypoint = jar.read("dev/spotifyintegration/SpotifyIntegration.class")
        if targets[version].get("namespace") == "official":
            require(b"net/minecraft/client/Minecraft" in entrypoint, "Release JAR is missing official Minecraft names")
            require(b"net/minecraft/class_310" not in entrypoint, "Unobfuscated release contains intermediary names")
        else:
            require(b"net/minecraft/class_310" in entrypoint, "Release JAR was not remapped to intermediary names")
        nested = [item["file"] for item in metadata.get("jars", [])]
        require(len(nested) == 3 and all(name in jar.namelist() for name in nested),
                "Missing nested MediaSession, Kotlin or JNA dependency")
        for name in ("mediasession", "kotlin-stdlib", "jna"):
            require(any(name in path.lower() for path in nested), f"Missing bundled library: {name}")
        require("LICENSE" in jar.namelist() and "THIRD_PARTY_NOTICES.md" in jar.namelist(), "Missing license notices")
        require(not any(re.match(r"(?:net/minecraft/|org/junit/)", name) for name in jar.namelist()),
                "Minecraft or test classes were bundled in the release")
    print(f"Verified Minecraft {version} release: {jar_path}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("version", nargs="?")
    parser.add_argument("--catalog", action="store_true")
    parser.add_argument("--jar", type=Path, help="Check a specific release JAR")
    args = parser.parse_args()
    targets = json.loads(CATALOG.read_text())
    if args.catalog:
        verify_catalog(targets)
    if args.version:
        verify_jar(args.version, targets, args.jar)
    require(args.catalog or args.version, "Supply --catalog or a Minecraft version")


if __name__ == "__main__":
    main()
