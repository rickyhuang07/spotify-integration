# Third-party notices

Spotify Integration's new code is licensed under Apache License 2.0. See LICENSE.

The installable mod bundles these libraries:

| Component | Version | License | Upstream |
| --- | --- | --- | --- |
| MediaSession | 2.0.0 | Apache-2.0 | https://github.com/Polyfrost/MediaSession |
| Kotlin standard library | 2.4.20 | Apache-2.0 | https://github.com/JetBrains/kotlin |
| Java Native Access (JNA) | 5.17.0 | Apache-2.0 option of its dual license | https://github.com/java-native-access/jna |
| mediaremote-adapter (inside MediaSession) | Upstream bundled version | BSD-3-Clause | https://github.com/ungive/mediaremote-adapter |

MediaSession is by Polyfrost and its contributors. Kotlin is by JetBrains and its contributors. JNA is by its respective copyright holders; its bundled license and notices are retained. The mediaremote-adapter copyright is (c) 2025 Jonas van den Berg and contributors; the complete BSD notice is retained in `licenses/mediaremote-adapter-BSD-3-Clause.txt` and inside the bundled MediaSession JAR.

The GUI is inspired by OneClient's EvergreenHUD and PolyPlus features. Their source was used as a feature/API reference; their GPL GUI code, branding, icons, fonts and artwork are not bundled in this project. No Spotify logo, music or lyrics are included. Runtime album art and track metadata come from the user's existing media session.

Minecraft, Fabric Loader, Fabric API and Minecraft's own libraries are not redistributed in the release JAR. Fabric API and Loader must be installed separately. Gson and SLF4J are supplied by Minecraft's runtime. Development tools and test dependencies are not included in the release.
