# Spotify Integration

A standalone, client-side Minecraft mod inspired by OneClient's media HUD and menu controls. It uses **Polyfrost's MediaSession backend**, the same media library used by EvergreenHUD and PolyPlus, with a new Minecraft-native interface. OneClient, OneConfig and PolyPlus are not required.

**Initial target: Minecraft 1.21.1 · Fabric · Java 21.** The target client/version was unspecified when this workspace was created. This JAR requires a client that allows third-party Fabric mods for 1.21.1; it cannot be installed into clients that prohibit custom mods. Forge, NeoForge, Ornithe and other Minecraft versions need separate ports.

## Install

1. Install Fabric Loader **0.16.14 or newer** for Minecraft **1.21.1** in your chosen launcher.
2. Add [Fabric API for 1.21.1](https://modrinth.com/mod/fabric-api/versions?g=1.21.1) to that instance's `mods` folder.
3. Copy `dist/spotify-integration-1.0.0.jar` into the same folder.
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

Install a JDK 21 and run:

```sh
./gradlew build
./gradlew runClient
```

The normal Gradle build writes the installable JAR to `build/libs/spotify-integration-1.0.0.jar`; the `-sources.jar` is for source browsing. Fabric API remains an external mod dependency. MediaSession, Kotlin standard library and JNA are included in the mod JAR.

On the Mac where this workspace was created, a project-local JDK is available at:

```sh
export JAVA_HOME="$HOME/.local/share/spotify-integration/java/Contents/Home"
./gradlew build
```

Open `spotify-integration.code-workspace` in VS Code. Build and development-launch tasks are included; the Java/Gradle extensions are recommended in the workspace.

Source layout:

| Area | Location |
| --- | --- |
| Fabric hooks, key bindings, lifecycle | `src/main/java/dev/spotifyintegration/SpotifyIntegration.java` |
| Desktop media adapter and artwork | `src/main/java/dev/spotifyintegration/media/` |
| HUD, settings and position editor | `src/main/java/dev/spotifyintegration/ui/` |
| Persistent settings | `src/main/java/dev/spotifyintegration/config/ModConfig.java` |
| Layout and hit-testing tests | `src/test/java/dev/spotifyintegration/ui/CardLayoutTest.java` |

To port to another loader/version, keep the `media/MediaController` adapter and replace the Fabric hooks and Minecraft GUI code. Do not assume changing only the version in the manifest is sufficient.

## Validation

See [BUILD_VERIFICATION.md](BUILD_VERIFICATION.md) for the checks performed on the supplied JAR and the remaining in-game checks.

## Upstream and licensing

- [OneLauncher](https://github.com/Polyfrost/OneLauncher): the user-provided starting point; the launcher itself does not contain the in-game HUD.
- [EvergreenHUD media HUD](https://github.com/Polyfrost/EvergreenHUD/tree/oneconfig/src/main/kotlin/org/polyfrost/evergreenhud/client/hud/media) and [PolyPlus media controls](https://github.com/Polyfrost/PolyPlus/tree/main/src/main/kotlin/org/polyfrost/polyplus/client/media): feature and architecture references.
- [MediaSession](https://github.com/Polyfrost/MediaSession): reused Apache-2.0 backend, version 2.0.0.

This project's interface and glue code are new Apache-2.0 code, rather than a copy of the GPL HUD implementations. Third-party attribution is in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), with license texts in `licenses/`. This is an unofficial project, unaffiliated with Spotify, Mojang or Polyfrost.
