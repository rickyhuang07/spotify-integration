# Build verification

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
