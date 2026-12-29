# Goosker's Compass

A Fabric 1.20.1 horizontal compass HUD for Goosker's Medieval Modpack. It uses Minecraft's text renderer, custom pixel-art HUD assets, and Hytale/Skyrim-style bearing markers.

## Features

- N / E / S / W indicators with minor heading ticks
- No tick rendered directly behind the N / E / S / W letters
- White multiplayer locator dots on the compass, including players outside client render distance
- Nearby Xaero waypoints
- Activated Waystones support
- XMXW-aware Waystone/Xaero de-duplication
- Server Waypoint support using the normal waypoint icon
- User-authored 20x20 marker assets for waypoint, Waystone, death, and spawn
- Three age-based death-marker stages: normal, decayed, fully decayed
- Per-world, on-disk cache of death waypoint coordinates: going beyond the 10,000-block fade distance does not discard a known death; the icon reappears when you return within the fade distance
- Death-stage thresholds scale automatically with the configured recent-death count
- Without Forgotten Graves, deaths are captured directly and recovered from Minecraft’s last-death position, even without Xaero
- Forgotten Graves markers use actual server grave positions and are removed when retrieved, including across dimension travel and reconnects. Without Forgotten Graves, the vanilla/Xaero death-history fallback is unchanged.
- Recent-death limits and icon stages apply separately within each dimension
- Bed/custom respawn marker synced from the server; default world spawn is intentionally ignored
- Horizontal and vertical marker range filters
- Distance-based marker fading with separate waypoint and spawn/death distances and strengths
- Live compass preview in the Mod Menu config screen while adjusting settings
- Marker icons render above the N / E / S / W letters and heading ticks
- Custom 19x19 compass end-cap textures
- Full-width configurable translucent compass background
- HUD toggle "Hide with Tab (Player List)" (enabled by default)
- Mod Menu configuration screen
- Configurable HUD width, position, scale, opacity, compass span, ranges, marker categories, labels, distances, and death count
- Reflection/optional-integration design: Xaero, Waystones, XMXW, Server Waypoint, and Forgotten Graves are not bundled

## Defaults

- Waypoint fade-out distance: 2,500 blocks (90% at 250, 80% at 500 with default strength)
- Spawn/death fade-out distance: 10,000 blocks
- Waypoint range: automatically at least the waypoint fade-out distance
- Vertical range: 100 blocks
- Death markers: 3 most recent
- Deaths ignore normal distance limits: enabled
- Compass span: 120 degrees

## Build

The GitHub Actions build validates the boss-bar mixin metadata before publishing the artifact.

Requires Java 17.

Windows:

```bat
gradlew.bat build
```

Linux/macOS:

```sh
./gradlew build
```

The included bootstrap wrapper downloads Gradle 8.7 on first use if the standard wrapper JAR is not present. Output jars are written to `build/libs/`.

## Runtime

Required:

- Fabric Loader
- Fabric API

Optional integrations:

- Mod Menu 7.x
- Xaero's Minimap 25.x
- Xaero's World Map 1.40.x
- Waystones 14.x
- XMXW 2.x
- Server Waypoint 3.x
- Forgotten Graves 3.x

The bed/spawn indicator requires Goosker's Compass on the server as well as the client. It only appears after the player explicitly sets a respawn point; vanilla's default world spawn is intentionally ignored. The compass itself and client-side waypoint integrations still work without server installation.

Forgotten Graves compatibility requires beta-1.0.0 on both the client and server (singleplayer includes the integrated server). The server reads the grave mod's persisted, per-player records across every dimension and sends only unretrieved grave coordinates and timestamps; updates replace the previous snapshot, including when it is empty. The old vanilla/Xaero death cache is not read or merged in grave mode, so recovered death waypoints cannot reappear. Regular waypoints remain unchanged. The server checks every 10 ticks and sends a packet only when the active list changes. No chunks are loaded by this integration.

The list is limited to Forgotten Graves' retained backup records (its default is 15, configurable up to 40). If backups are disabled or an unretrieved grave has aged out of those records, it will not appear in the compass. A grave removed by another mechanism without changing its backup's retrieval status may remain listed. On servers without this update, a client with Forgotten Graves installed suppresses legacy death icons rather than displaying unverified graves.

For worlds without Forgotten Graves, death waypoint cache files are stored in `config/gooskers-compass/death-cache/`, separated by a hashed world/server identity. When Goosker's Modpack Utility's persistent e4mc Xaero world-ID feature is enabled on both sides, the cache follows that stable identity across changing e4mc addresses. Otherwise it uses the actual multiplayer address to prevent mixing unrelated worlds. Xaero must supply a death waypoint at least once **after this version is installed** for it to be cached; the mod does not guess which older Xaero folders belong to the same world. The 10,000-block fade distance is still purely visual and can be adjusted in Mod Menu.

## Player locator (beta-2.0.0)

The player locator adapts Minecraft Java 1.21.6's server-controlled locator behavior to the Fabric 1.20.1 compass. Install on both client and server. It shows other living players in the same dimension across the world (not only those in loaded client chunks), and hides sneaking/crouching, invisible, or skull/head/carved-pumpkin-wearing players. Spectators can see other spectators; non-spectators cannot. The server sends only quantized bearings, pitch, and distance-size tiers, not names, exact coordinates, or player UUIDs. It checks every two server ticks and sends updates only when the snapshot changes.

Dots are white, adapt from five to two pixels based on distance, and are clipped to the bar's horizontal bounds. They appear within 120 degrees of the view (or the configured compass span when narrower); compact above/below-screen arrows depend on camera pitch. No XP-bar replacement is added. The exact vanilla 1.21.6 waypoint command, color/style customization and transmit/receive attributes are not backported.

- Client: Mod Menu → Goosker's Compass → Configure → Markers → Player locator dots (default on).
- Server: `/gamerule compassLocatorBar false` disables the feature for everyone; `true` enables it (default).

## Config

`config/gooskers-compass.json`

Or use **Mods -> Goosker's Compass -> Configure** with Mod Menu installed.

### Boss-bar layout (beta-1.1.14)

Under **Mod Menu → Goosker's Compass → Layout**, enable **Boss bars below compass** (on by default) and choose the gap in pixels. The layout page previews a sample Ender Dragon bar below the compass. This moves the entire vanilla boss-bar overlay, including its title, and does not alter boss mechanics.
