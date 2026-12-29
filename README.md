# Spotify Integration

A standalone, client-side Minecraft mod inspired by OneClient's media HUD and menu controls. It uses **Polyfrost's MediaSession backend**, the same media library used by EvergreenHUD and PolyPlus, with a new Minecraft-native interface. OneClient, OneConfig and PolyPlus are not required.

**Default target: Minecraft 26.1.1 · Fabric · Java 25.** The Minecraft 26 port uses official class names and the GUI extraction API. The previous 1.21–1.21.11 builds remain selectable with Java 21 toolchains. Install the JAR matching your exact Minecraft version. This requires a client that allows third-party Fabric mods. Forge, NeoForge and Ornithe need separate ports. See [Validation](#validation) for the current verification limits.

## Install

1. Install Fabric Loader **0.18.4 or newer** for **Minecraft 26.1.1** in your launcher. For the older targets, use **0.16.14+** for 1.21–1.21.8, **0.17.2+** for 1.21.9–1.21.10, or **0.18.2+** for 1.21.11. Fabric API may require a newer loader; use a loader satisfying both mods.
2. Add [Fabric API matching your Minecraft version](https://modrinth.com/mod/fabric-api/versions) to that instance's `mods` folder.
3. For 26.1.1, use the locally built [release JAR](dist/spotify-integration-1.0.0+mc26.1.1.jar), or build the matching mod JAR as described below. GitHub Actions also produces artifacts for each version after a successful **Build Minecraft versions** run. Copy `spotify-integration-1.0.0+mc26.1.1.jar` into the same folder. Install only one version of this mod; the `-sources.jar` is for developers.
4. Open the **Spotify desktop app**, start playback there, and launch Minecraft.
5. Press **M** in-game, or use the **Spotify** button on the title/pause menu.

With [Mod Menu](https://modrinth.com/mod/modmenu) installed for your Minecraft version, you can also open **Mods → Spotify Integration → Configure**. This opens the same settings and HUD editor; changes use the existing `config/spotify-integration.json` file and save when you leave the screen. Mod Menu is optional and is installed separately.

The mod controls the existing desktop player; Spotify handles audio playback. There is no OAuth setup, client secret, token storage, Spotify API account, or Premium requirement imposed by this mod. Available controls depend on what the player exposes to the operating system. This is not an embedded Spotify streaming player.

## Features and controls

- Transparent in-game HUD with track, artist, cover image, playback state, elapsed time and progress. Text shadows keep labels readable without a solid background covering the game.
- Previous, play/pause and next controls in the control screen.
- Click the progress bar to seek when the desktop player supports it.
- Open **Move / resize HUD** to drag the card into position or pull any corner handle to resize it smoothly. Resizing keeps the card’s proportions, stays within the screen, and saves automatically. **Reset** restores the default position and size. You can also hide the HUD while paused.
- Spotify-only filtering by default; optionally show other system media players.
- Optional menu button. Config survives restarts and GUI-scale changes.
- Rebind **Open Spotify controls** under Options → Controls → Key Binds → Spotify Integration. Optional playback hotkeys start unbound.

Playback buttons do not intercept mouse input during ordinary gameplay. Press M to use the interactive card. The HUD hides when no matching media session exists or when Minecraft's HUD is hidden with F1. The settings preview remains available when nothing is playing.

Settings are saved to your Minecraft instance's `config/spotify-integration.json`. No credentials are stored. Album covers remain in memory; no music files are downloaded or saved by this mod.

## Desktop support

MediaSession supplies macOS, Windows and Linux backends. Windows uses system media sessions, Linux uses MPRIS, and macOS uses the library's bundled MediaRemote adapter and app fallbacks. Actual session discovery, art, seeking and control support vary by OS and player. Native desktop Spotify is the primary target. Browser playback can appear under the browser's identity; try **Source: all media** if needed.

## Develop

Launch the wrapper with **Java 17 or newer**. Gradle selects an installed JDK 25 or downloads one automatically using the daemon JVM criteria in `gradle/gradle-daemon-jvm.properties`. Missing compiler toolchains are provisioned with the Foojay resolver configured in `settings.gradle`. The first build needs internet access:

```sh
./gradlew build
```

The default build creates `build/26.1.1/libs/spotify-integration-1.0.0+mc26.1.1.jar`. Start a development instance with `./gradlew runClient`.

You can also select a target explicitly:

```sh
./gradlew build -Pminecraft_version=26.1.1
./gradlew runClient -Pminecraft_version=26.1.1
```

To include Mod Menu in a development launch, add `-Pwith_modmenu=true`. Its matching API version is selected from the version catalog; Mod Menu is never bundled into the release JAR.

Build outputs and development game directories are separated by Minecraft version. Fabric API remains an external mod dependency. MediaSession, Kotlin standard library and JNA are included in each mod JAR.

Thirteen releases are configured: **26.1.1**, plus **1.21, 1.21.1, 1.21.2, 1.21.3, 1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.9, 1.21.10 and 1.21.11**. To build and check them all, install Python 3 and launch the wrapper with Java 17 or newer. Gradle provisions missing JDKs 21 and 25:

```sh
python3 scripts/build_all.py
```

GitHub Actions uses the same version catalog to compile, test and check the packaged JAR for every release. Minecraft 26.1.1 builds use Loom's unobfuscated plugin, with no Yarn mappings or remapping; the 1.21 builds use the remapping plugin. Each artifact is labeled with its Minecraft version. The manifest accepts only that exact version so the loader rejects mismatched JARs before initialization.

The old `dist/spotify-integration-1.0.0.jar`, if present in a local workspace, is the original 1.21.1-only artifact; these source changes do not update it.

On the original development Mac, the local JDK 21 can bootstrap the wrapper without a system-wide JDK installation:

```sh
JAVA_HOME="$HOME/.local/share/spotify-integration/java/Contents/Home" ./gradlew build
```

Open `spotify-integration.code-workspace` in VS Code. Build and development-launch tasks target 26.1.1 and inherit your Java environment; the daemon criteria select JDK 25 for Gradle. The Java/Gradle extensions are recommended in the workspace.

Source layout:

| Area | Location |
| --- | --- |
| Minecraft 26 Fabric hooks, screens and artwork | `src/minecraft26/java/dev/spotifyintegration/` |
| Legacy 1.21 Fabric hooks and screens | `src/main/java/dev/spotifyintegration/` |
| Version selection and dependencies | `gradle/minecraft-versions.json` |
| Version-specific GUI, input and Fabric adapters | `src/compat/` |
| Shared desktop media adapter, settings and layout | `src/shared/java/dev/spotifyintegration/` |
| Layout, hit-testing and move/resize tests | `src/test/java/dev/spotifyintegration/ui/` |

To add a future version, update the catalog and supply adapters for any changed APIs. To port to another loader, keep the `media/MediaController` adapter and replace the Fabric hooks and Minecraft GUI code.

## Validation

The 26.1.1 release builds successfully with Java 25, all twelve shared tests pass, and the packaged JAR passes the metadata/dependency checks. The actual release JAR also passes an automated client smoke test in a clean Minecraft 26.1.1/Fabric 0.18.4 instance on macOS ARM64: menu entry points, control/editor screen rendering, settings clicks, scaling, HUD dragging, four-corner resizing, reset, configuration persistence, artwork decoding/upload/release, and clean shutdown. The bundled media backend starts without reporting an error. Live Spotify playback commands/seeking, in-world HUD rendering, and Windows/Linux behavior still require manual validation. See [BUILD_VERIFICATION.md](BUILD_VERIFICATION.md) for details.

## Upstream and licensing

- [OneLauncher](https://github.com/Polyfrost/OneLauncher): the user-provided starting point; the launcher itself does not contain the in-game HUD.
- [EvergreenHUD media HUD](https://github.com/Polyfrost/EvergreenHUD/tree/oneconfig/src/main/kotlin/org/polyfrost/evergreenhud/client/hud/media) and [PolyPlus media controls](https://github.com/Polyfrost/PolyPlus/tree/main/src/main/kotlin/org/polyfrost/polyplus/client/media): feature and architecture references.
- [MediaSession](https://github.com/Polyfrost/MediaSession): reused Apache-2.0 backend, version 2.0.0.

This project's interface and glue code are new Apache-2.0 code, rather than a copy of the GPL HUD implementations. Third-party attribution is in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), with license texts in `licenses/`. This is an unofficial project, unaffiliated with Spotify, Mojang or Polyfrost.
