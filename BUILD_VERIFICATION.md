# Build verification

## Minecraft 1.21.x source update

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
