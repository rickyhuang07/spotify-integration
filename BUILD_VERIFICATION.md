# Build verification

## Transparent HUD background — 2026-12-29

Removed the dark full-card panel, its drop shadow and the top separator in both renderers. The card now leaves the space behind its contents transparent. Text uses a small shadow for readability. Album art, playback controls, progress, moving/resizing and saved settings remain available.

The 26.1.1 and 1.21.1 builds and all twelve existing tests passed. The actual 26.1.1 release JAR also passed the client smoke test with Mod Menu; the editor screenshot was visually inspected to confirm the panel is gone. Packaging checks passed for both targets. No new tests were added for this rendering-only change.

Current distributable: `dist/spotify-integration-1.0.0+mc26.1.1.jar` (4,211,488 bytes).

SHA-256: `08f258c46130587f71d78c2b24040174c2147dbd178a4ad08a5f416bad6eec0e`.

The records below describe earlier releases.

## Corner resizing — 2026-12-29

The HUD editor now shows four corner handles and an outline. Dragging inside the card moves it; dragging a handle smoothly resizes it while keeping its proportions and anchoring the opposite corner. Hovered/active handles highlight in white. Resizing stays inside the viewport and supports 0.5×–3× scale (or the maximum that fits). The existing configuration file stores the resulting size/position, and Reset restores the default. The settings entry is now **Move / resize HUD**. Gesture math is shared between the 26.1.1 and legacy screens.

Validation:

- The 26.1.1 and 1.21.1 Gradle builds pass all twelve JUnit tests and release packaging checks.
- Eight new gesture tests cover all corners, opposite anchors, aspect ratio, grabbing inside a handle without a jump, screen boundaries, min/max size, small viewports, movement, releasing, and edge hit targets.
- The actual 26.1.1 release JAR passed the client test with Mod Menu 18.0.2: all four corner mouse gestures, anchors, stopping on release, Reset, dragging, configuration reload, and return navigation. The process exited with code 0.
- Visually inspected the rendered editor screenshot at `run/26.1.1-modmenu-smoke/screenshots/hud-editor.png`. Runtime log: `build/26.1.1/smoke/modmenu-client.log`.

Current distributable: `dist/spotify-integration-1.0.0+mc26.1.1.jar` (4,211,543 bytes).

SHA-256: `034683a6b3d068ac9cda4626817d89b6bce2d59f437adc60681c56beede9f2e5`.

The records below describe earlier builds. Live playback commands and the in-world HUD remain outside these UI checks.

## Optional Mod Menu integration — 2026-12-29

Registered a `modmenu` config-screen entrypoint that opens the existing Spotify settings with the initialized mod instance and Mod Menu as the parent screen. Settings, HUD editing and saving continue to use the same configuration file. Mod Menu is a compile-only dependency, selected per Minecraft target, and is neither required nor bundled. Development launches can opt in with `-Pwith_modmenu=true`.

The 26.1.1 and legacy 1.21.1 builds and all four shared tests pass. Packaging checks for both targets now also verify the Mod Menu entrypoint/class, its optional dependency status, and the absence of bundled Mod Menu classes. An automated test using the 26.1.1 release JAR with Mod Menu 18.0.2 verified factory registration, opening settings through Mod Menu's config action, changing/persisting settings, and returning to Mod Menu. The release also passes the client smoke test with Mod Menu absent. Both client processes exited with code 0.

Updated distributable: `dist/spotify-integration-1.0.0+mc26.1.1.jar` (4,207,420 bytes).

SHA-256: `034e0880f8be42dee26f035162ee57e332160704ec3c6831884a6307945abc02`.

Local test logs: `build/26.1.1/smoke/modmenu-client.log` and `build/26.1.1/smoke/release-client.log`. The earlier build record below describes the release before this integration.

## Automatic Java setup

Gradle now has Java 25 daemon criteria and official Adoptium download URLs for macOS/Linux ARM64 and x86_64, and Windows x86_64. The wrapper can start on the existing Java 21; Gradle then selects or provisions Java 25. The Foojay resolver supplies missing compiler toolchains, including Java 21 for the legacy targets. Java auto-download is enabled in project properties.

The 2026-12-29 verification run successfully used Gradle 9.4.0 with the installed Adoptium Java 25.0.5.1 supplied by the VS Code Java extension. The wrapper was bootstrapped with the existing local Java 21. Dependency and asset downloads completed with authorized network/cache access; automatic JDK downloading was not needed.

## Minecraft 26.1.1 source port

26.1.1 is now the default build target. Its version catalog entry uses Fabric API 0.145.4+26.1.1, Fabric Loader 0.18.4+, and Java 25. Loom was upgraded to 1.15.5 with Gradle 9.4.0. The build selects `net.fabricmc.fabric-loom` for this unobfuscated target and `net.fabricmc.fabric-loom-remap` for legacy 1.21 builds.

The 26.1.1 source set uses Mojang's class names, `GuiGraphicsExtractor`/`extractRenderState`, the HUD element registry, `KeyMappingHelper`, `MouseButtonEvent`, and explicit dynamic texture registration. Config, media control, and card layout are shared with the older builds. Resources declare Java 25 and exactly Minecraft 26.1.1. Packaging checks now distinguish official names from intermediary names and check each target's Java bytecode level.

Reference sources: [Fabric 26.1 migration notes](https://fabricmc.net/2026/03/14/261.html), [Fabric's 26.1.1 example build](https://github.com/FabricMC/fabric-example-mod/tree/26.1.1), and the [Fabric 26.1 screen API](https://github.com/FabricMC/fabric/tree/26.1/fabric-screen-api-v1).

### Verified release — 2026-12-29

Fixed three incorrect Java image API calls in the 26.1.1 artwork decoder: `ImageReader.getWidth(0)` and `BufferedImage.getWidth()` had incorrectly been converted to Minecraft-style `width()` calls during the source port.

Successful checks on macOS ARM64:

- `./gradlew build -Pminecraft_version=26.1.1`: compiled all selected production sources, built the release, and passed all four JUnit tests using Java 25.
- `python3 scripts/verify_build.py --catalog 26.1.1`: verified all thirteen adapter selections and the 26.1.1 release metadata, bytecode, official Minecraft names, nested libraries and notices.
- Launched the development client with Minecraft 26.1.1, Fabric Loader 0.18.4 and Fabric API 0.145.4+26.1.1.
- Ran an automated client smoke test for title-menu entry, control-screen rendering, settings clicks, scaling, HUD-editor rendering, dragging/release, configuration reload, and synthetic PNG artwork decode/upload/release. Also verified the pause-screen menu hook using a non-world pause screen; an actual paused world remains a manual check.
- Repeated the successful smoke test with the actual release JAR in a separate clean instance, `fabric.development=false`, the original Minecraft client JAR, and Fabric API in `mods`. Production source output, MediaSession, Kotlin and JNA were removed from the launch classpath so the mod's nested dependencies were exercised. The media backend reported no initialization problem and the client exited with code 0.
- Verified the copied distributable with `python3 scripts/verify_build.py 26.1.1 --jar dist/spotify-integration-1.0.0+mc26.1.1.jar`.

Release: `dist/spotify-integration-1.0.0+mc26.1.1.jar` (4,206,393 bytes).

SHA-256: `7a3f692a993ff5951b45c8425fa1fcd13dfad65b3d8147f3dc31ad4d2b93c443`.

Local smoke harness and logs are in `build/26.1.1/smoke/` (ignored build output). The clean-instance result is in `run/26.1.1-release-smoke/smoke-result.txt`:

```text
PASS: title/pause buttons, control screen rendering, settings clicks, scaling, HUD editor rendering, dragging/release, config persistence, artwork decode/upload/release; backend status=null
```

The smoke test uses synthetic artwork and does not issue Spotify playback commands or seek. Live Spotify discovery/metadata updates, playback controls, seeking, the HUD in a loaded world, keybinding behavior, third-party client compatibility, and Windows/Linux operation still need manual acceptance testing. The test helper is not included in the distributed JAR. Development/offline launches also emit expected Realms authentication messages; no paid account session was used for this test.

To reproduce the build and packaging checks:

```sh
./gradlew build -Pminecraft_version=26.1.1
python3 scripts/verify_build.py --catalog 26.1.1
```

Use a clean Fabric 26.1.1 instance with matching Fabric API to complete the remaining manual checks. Do not substitute the original 1.21.1 JAR.

## Minecraft 1.21.x source update (earlier verification)

The build now selects Minecraft, Yarn, Fabric API, minimum Fabric Loader, and six compatibility adapters from `gradle/minecraft-versions.json`. It contains a target for every release from 1.21 through 1.21.11. Each output has its own `+mc<VERSION>` suffix and an exact Minecraft dependency in `fabric.mod.json`.

Current local checks:

- Compiled all 14 selected production sources for Minecraft 1.21.1 with Java 21, including the new compatibility adapters, using the cached dependencies listed below.
- Passed all four existing JUnit layout/input-coordinate tests.
- Verified that all twelve targets select exactly one implementation of each compatibility class.
- Manually packaged and remapped the updated 1.21.1 sources using the cached Tiny Remapper and libraries. The resulting `build/1.21.1/manual-check/release.jar` passed `scripts/verify_build.py`, including the metadata, intermediary class names, compatibility classes, nested dependencies and license checks. This is a local verification artifact, not a Gradle-produced release.
- Attempted the upgraded wrapper build with a writable temporary Gradle home. It stopped before project configuration with `UnknownHostException: services.gradle.org` while fetching Gradle 9.2.1.

Dependency downloads are blocked in this environment. The request for expanded network access was rejected, so the upgraded Gradle/Loom build and the other eleven Minecraft targets have not been executed here. The GitHub Actions workflow compiles, tests, remaps and inspects each target independently when pushed. A configured workflow is not evidence that those builds have passed. No live Minecraft session has been run for this update.

To reproduce the full build on a machine with network access and JDK 21:

```sh
python3 scripts/build_all.py
```

For one target:

```sh
./gradlew build -Pminecraft_version=1.21.8
python3 scripts/verify_build.py 1.21.8
```

The packaging check verifies exact Minecraft/loader metadata, client entrypoint, all compatibility classes, intermediary remapping, nested backend dependencies and notices. It also rejects accidental Minecraft/test classes in the output.

Repeat the manual checklist below on each target version before claiming tested runtime compatibility. Include resizing/dragging on 1.21.6+ and clicking/keybinding configuration on 1.21.9+ because those APIs differ from the original target.

## Original 1.21.1 artifact

The following records describe the original `dist/spotify-integration-1.0.0.jar`, not a newly built 1.21.x release.

Validated on macOS ARM64 with Java 21.0.13.1.

The execution environment prevents Gradle from starting its local daemon socket, so `./gradlew build` could not complete here. The supplied release was instead compiled and remapped directly using the same public Minecraft/Fabric artifacts and Fabric's Tiny Remapper. The standard Gradle project is included for regular development outside that environment.

Checks performed:

- Compiled every production Java source with `javac --release 21` against Minecraft 1.21.1, Yarn 1.21.1+build.3, Fabric API 0.116.19+1.21.1, Fabric Loader 0.16.14 and MediaSession 2.0.0.
- Verified the Minecraft client and compile-time library downloads against their published SHA-1 digests. Verified the Gradle distribution against its published SHA-256 digest.
- Ran four JUnit tests for HUD bounds across GUI scales, mouse-coordinate conversion, drag clamping and duration formatting. All passed.
- Remapped the mod from Yarn's named namespace to Fabric's intermediary namespace using Tiny Remapper 0.10.4.
- Validated the release ZIP, Fabric metadata, client entrypoint and nested library manifests.
- Loaded MediaSession and its Kotlin/JNA dependencies on this Mac, verified Spotify filter configuration, and confirmed the backend reports the OS as supported. This smoke check did not start playback or poll media sessions.
- Checked that no Minecraft classes or development/test libraries are distributed in the mod.

Not yet validated in a live Minecraft session: the rendered appearance, desktop Spotify discovery, artwork, playback commands, seeking, client-specific menu compatibility, and Windows/Linux behavior. Compilation and automated tests are not an end-to-end gameplay test.

Manual acceptance checklist:

1. Install the release and Fabric API into a clean Fabric 1.21.1 instance.
2. Start Spotify desktop playback and confirm track, artist, art and progress appear.
3. Press M; test play/pause, previous, next and seeking where supported.
4. Move and resize the HUD, restart the game, and confirm the settings persist.
5. Pause Spotify and check the hide-when-paused option; close Spotify and check the HUD disappears.
6. Change GUI scale/window size and test the title/pause-menu buttons in the intended client.

The target client and Minecraft version need to be confirmed before claiming compatibility with a particular third-party client.
