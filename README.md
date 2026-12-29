# Spotify Integration

A standalone, client-side Minecraft mod inspired by OneClient's media HUD and menu controls. It uses **Polyfrost's MediaSession backend**, the same media library used by EvergreenHUD and PolyPlus, with a new Minecraft-native interface. OneClient, OneConfig and PolyPlus are not required.

**Default target: Minecraft 26.1.1 · Fabric · Java 25.** The Minecraft 26 port uses official class names and the GUI extraction API. The previous 1.21–1.21.11 builds remain selectable with Java 21 toolchains. Install the JAR matching your exact Minecraft version. This requires a client that allows third-party Fabric mods. Forge, NeoForge and Ornithe need separate ports. See [Validation](#validation) for the current verification limits.

## Install

1. Install Fabric Loader **0.18.4 or newer** for **Minecraft 26.1.1** in your launcher. For the older targets, use **0.16.14+** for 1.21–1.21.8, **0.17.2+** for 1.21.9–1.21.10, or **0.18.2+** for 1.21.11. Fabric API may require a newer loader; use a loader satisfying both mods.
2. Add [Fabric API matching your Minecraft version](https://modrinth.com/mod/fabric-api/versions) to that instance's `mods` folder.
3. Build the matching mod JAR as described below, or download the artifact for your version from a successful **Actions → Build Minecraft versions** run in your GitHub repository. For 26.1.1, copy `spotify-integration-1.0.0+mc26.1.1.jar` into the same folder. Install only one version of this mod; the `-sources.jar` is for developers.
4. Open the **Spotify desktop app**, start playback there, and launch Minecraft.
5. Press **M** in-game, or use the **Spotify** button on the title/pause menu.

The mod controls the existing desktop player; Spotify handles audio playback. There is no OAuth setup, client secret, token storage, Spotify API account, or Premium requirement imposed by this mod. Available controls depend on what the player exposes to the operating system. This is not an embedded Spotify streaming player.

## Features and controls

- In-game card with track, artist, cover image, playback state, elapsed time and progress.
- Previous, play/pause and next controls in the control screen.
- Click the progress bar to seek when the desktop player supports it.
- Move the HUD with **Move HUD / reset**, adjust size, and hide it while paused.
- Spotify-only filtering by default; optionally show other system media players.
- Optional menu button. Config survives restarts and GUI-scale changes.
- Rebind **Open Spotify controls** under Options → Controls → Key Binds → Spotify Integration. Optional playback hotkeys start unbound.

Playback buttons do not intercept mouse input during ordinary gameplay. Press M to use the interactive card. The HUD hides when no matching media session exists or when Minecraft's HUD is hidden with F1. The settings preview remains available when nothing is playing.

Settings are saved to your Minecraft instance's `config/spotify-integration.json`. No credentials are stored. Album covers remain in memory; no music files are downloaded or saved by this mod.

## Desktop support

MediaSession supplies macOS, Windows and Linux backends. Windows uses system media sessions, Linux uses MPRIS, and macOS uses the library's bundled MediaRemote adapter and app fallbacks. Actual session discovery, art, seeking and control support vary by OS and player. Native desktop Spotify is the primary target. Browser playback can appear under the browser's identity; try **Source: all media** if needed.

## Develop

Install **JDK 25** and select it for Gradle (`JAVA_HOME` and your IDE's Gradle JVM). On macOS, after installing a JDK 25:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"
./gradlew build
```

The default build creates `build/26.1.1/libs/spotify-integration-1.0.0+mc26.1.1.jar`. Start a development instance with `./gradlew runClient`.

You can also select a target explicitly:

```sh
./gradlew build -Pminecraft_version=26.1.1
./gradlew runClient -Pminecraft_version=26.1.1
```

Build outputs and development game directories are separated by Minecraft version. Fabric API remains an external mod dependency. MediaSession, Kotlin standard library and JNA are included in each mod JAR.

Thirteen releases are configured: **26.1.1**, plus **1.21, 1.21.1, 1.21.2, 1.21.3, 1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.9, 1.21.10 and 1.21.11**. To build and check them all, install Python 3 and both JDKs 21 and 25, and run Gradle with JDK 25:

```sh
python3 scripts/build_all.py
```

GitHub Actions uses the same version catalog to compile, test and check the packaged JAR for every release. Minecraft 26.1.1 builds use Loom's unobfuscated plugin, with no Yarn mappings or remapping; the 1.21 builds use the remapping plugin. Each artifact is labeled with its Minecraft version. The manifest accepts only that exact version so the loader rejects mismatched JARs before initialization.

The old `dist/spotify-integration-1.0.0.jar`, if present in a local workspace, is the original 1.21.1-only artifact; these source changes do not update it.

For legacy 1.21 builds, a local JDK 21 is available on the original development Mac. Its location can be supplied as an additional toolchain search path while keeping Gradle itself on JDK 25:

```sh
./gradlew build -Pminecraft_version=1.21.1 \
  -Dorg.gradle.java.installations.paths="$HOME/.local/share/spotify-integration/java/Contents/Home,$JAVA_HOME"
```

Open `spotify-integration.code-workspace` in VS Code and select JDK 25 for Gradle. Build and development-launch tasks target 26.1.1 and inherit your Java environment; the Java/Gradle extensions are recommended in the workspace.

Source layout:

| Area | Location |
| --- | --- |
| Minecraft 26 Fabric hooks, screens and artwork | `src/minecraft26/java/dev/spotifyintegration/` |
| Legacy 1.21 Fabric hooks and screens | `src/main/java/dev/spotifyintegration/` |
| Version selection and dependencies | `gradle/minecraft-versions.json` |
| Version-specific GUI, input and Fabric adapters | `src/compat/` |
| Shared desktop media adapter, settings and layout | `src/shared/java/dev/spotifyintegration/` |
| Layout and hit-testing tests | `src/test/java/dev/spotifyintegration/ui/CardLayoutTest.java` |

To add a future version, update the catalog and supply adapters for any changed APIs. To port to another loader, keep the `media/MediaController` adapter and replace the Fabric hooks and Minecraft GUI code.

## Validation

The legacy 1.21.1 sources compile with cached dependencies and the four shared layout tests pass. **The new 26.1.1 port has not been compiled or run here:** this environment has JDK 21, no cached Minecraft 26.1.1 dependencies, and blocked dependency downloads. The configured GitHub Actions job installs JDK 25 and checks the new target. A successful build and live game checks are required before claiming tested 26.1.1 compatibility. See [BUILD_VERIFICATION.md](BUILD_VERIFICATION.md) for details and the manual acceptance checklist.

## Upstream and licensing

- [OneLauncher](https://github.com/Polyfrost/OneLauncher): the user-provided starting point; the launcher itself does not contain the in-game HUD.
- [EvergreenHUD media HUD](https://github.com/Polyfrost/EvergreenHUD/tree/oneconfig/src/main/kotlin/org/polyfrost/evergreenhud/client/hud/media) and [PolyPlus media controls](https://github.com/Polyfrost/PolyPlus/tree/main/src/main/kotlin/org/polyfrost/polyplus/client/media): feature and architecture references.
- [MediaSession](https://github.com/Polyfrost/MediaSession): reused Apache-2.0 backend, version 2.0.0.

This project's interface and glue code are new Apache-2.0 code, rather than a copy of the GPL HUD implementations. Third-party attribution is in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), with license texts in `licenses/`. This is an unofficial project, unaffiliated with Spotify, Mojang or Polyfrost.
