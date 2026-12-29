# beta-2.0.0

- Added server-authoritative multiplayer locator dots, a white compact distance-adaptive indicator matching the compass's heading and scale.
- Honors same-dimension visibility, crouching, invisibility, head/pumpkin disguises and spectator visibility.
- Tracks online players beyond client entity tracking distance without loading chunks, and clears on disconnect or an empty snapshot.
- Client toggle in Markers and a server-wide compassLocatorBar gamerule.
- Retains beta-1.0.0 grave retrieval fixes.

# beta-1.0.0

- Replaced Forgotten Graves death-history markers with per-player, server-authoritative unretrieved grave snapshots across all dimensions.
- Clears recovered grave icons immediately on snapshot receipt, including an empty snapshot, and excludes old Xaero/vanilla cache markers in grave mode.
- Uses actual grave placement coordinates and timestamps, preserves regular waypoints and non-grave fallback, and sends updates only when changed (checked twice per second).
- Requires an updated client and server for Forgotten Graves. Retention follows the grave mod's saved backup records.

# beta-1.1.18

- Added HUD setting "Hide with Tab (Player List)", enabled by default, including for existing configs.
- Hides the compass while the Player List key is held (including rebound keys) and restores normal boss-bar placement while hidden.

## beta-1.1.17
- Record deaths every client tick independently of Xaero and compass visibility.
- Recover the server-synchronized vanilla last-death position on reconnect.
- Bind the cache to a stable world identity for the whole connection; use the save path for singleplayer and migrate the previous cache.
- Keep death points regardless of missing graves, chunk reloads, or old inferred recovery flags.
- Apply death count and age icons per dimension, retaining the configured appearance, ranges, and fading.
- Save newly discovered deaths immediately with atomic replacement; retry failed saves on refresh.
- Add disk-backed regression checks for dimension travel, reconnects, world isolation, duplicate sources, repeated deaths, and legacy cache migration.

## beta-1.1.16
- Cache death waypoints per identified world on disk independent of 10,000-block fade distance; returning near a distant death makes it eligible to appear again.
- Maintain separate death caches for different servers/worlds. Honor the Utility mod's persistent e4mc world ID when available.
- Do not suppress a death marker merely because a Forgotten Graves block entity is not exactly at the Xaero waypoint coordinates. Check nearby loaded chunks, and only hide after an observed grave is subsequently removed.
- No changes to compass artwork, other marker types, fade settings, or boss-bar layout.

## beta-1.1.15
- Fix startup crash caused by an incorrectly packaged boss-bar mixin annotation in the downloadable JAR.
- No changes to compass behavior, marker handling, HUD textures, or boss-bar layout settings.
- Add a GitHub Actions mixin metadata validation step.

## beta-1.1.14
- Optional vertical boss-bar relocation below the compass (includes boss-bar title).
- New Layout page in Mod Menu: adjustable boss-bar gap (0–80 px), with live compass and boss-bar preview.
- Preserve default behavior with the toggle disabled. No marker or texture changes.

# Changelog

## beta-1.1.13

- Added distance-based opacity fading for all compass marker icons.
- Waypoint, Waystone, and server-waypoint markers default to 90% opacity at 250 blocks, 80% at 500 blocks, and fully fade at 2,500 blocks.
- Spawn and death markers use a longer 10,000-block fade-out distance.
- Added configurable fade-distance and fade-strength controls for both marker groups.
- Added a live compass preview to the config screen so HUD changes can be viewed without closing Mod Menu.
- Spawn markers are allowed beyond the normal waypoint range so the longer persistent fade can work.

## beta-1.1.12

- Marker icons now render above N / E / S / W and heading ticks, so letters cleanly disappear behind overlapping markers.

## 0.1.11

- Replaced both compass end-cap textures with the final user-authored 19x19 cap artwork.
- Preserved the full-width translucent compass background and current frame geometry.

## 0.1.10

- Added custom 19x19 left and right compass end caps.
- Fixed the compass background fill so it spans the entire configured HUD width.
- Preserved the downward-pointing center marker, cardinal tick exclusions, death stages, and Forgotten Graves compatibility.

## 0.1.9

- Reworked Forgotten Graves compatibility to avoid a hard class dependency.
- Death markers remain visible while their chunk is unloaded and disappear when the loaded grave position no longer contains a Forgotten Graves grave block entity.

## 0.1.8

- Fixed the Fabric Loader invocation used by Forgotten Graves compatibility.

## 0.1.7

- Added optional Forgotten Graves support for hiding collected grave/death markers.

## 0.1.6

- Added three death-marker age stages.
- Newest third uses the normal death icon.
- Middle third uses the decayed death icon.
- Oldest third uses the fully decayed death icon.
- The age thresholds scale automatically with the configured death-marker count.

## 0.1.5

- Corrected user-authored marker mapping: waypoint flag, Waystone pillar, death icon, and spawn bed.
- Removed heading ticks directly behind N / E / S / W.
- Changed the center indicator to a downward-pointing triangle with no lower tail pixels.

## 0.1.4-alpha

- Rebuilt all four compass markers directly on native 20x20 canvases.
- No source icon is downsampled or rescaled.
- Waypoint, Waystone, Death, and Spawn each use a true 20x20 PNG.
- Spawn icon behavior remains unchanged: no marker until the player explicitly sets a respawn point.

## 0.1.3-alpha

- Rebuilt all four compass marker textures as true native 20x20 pixel sprites.
- Removed resampling from the large generated concept art.
- Spawn marker behavior is unchanged: no bed icon appears until the player explicitly sets a respawn point.

## 0.1.2-alpha

- Reverted the compass marker set to the first approved grayscale icons.
- Waypoint uses the original flag/emblem icon.
- Waystone uses the original pillar/monument icon.
- Death uses the original gravestone icon.
- Spawn uses the original bed icon.

## 0.1.1-alpha

- Replaced the original marker textures with the approved four-icon grayscale pixel set.
- Waypoint and server-waypoint markers share the flag/emblem icon.
- Waystones use the rune pillar icon.
- Death markers use the gravestone icon.
- Custom spawn uses the bed icon.
- Increased marker render size to 20 px.
- Custom-spawn marker explicitly requires a player-set respawn position.

## 0.1.0-alpha

- Initial compass HUD prototype.
- Xaero, Waystones, XMXW and Server Waypoint integration.
- Recent-death filtering, custom spawn sync and Mod Menu config screen.
