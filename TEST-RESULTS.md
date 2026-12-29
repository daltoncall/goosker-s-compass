# beta-1.0.0 tests

- PASS: compiled six modified/new Java classes targeting JVM class-file version 61, remapped against Minecraft 1.20.1 Yarn/intermediary mappings, and overlaid them on the original beta-1.1.18 release JAR; ZIP integrity and metadata version verified. Existing unrelated classes/assets unchanged.
- PASS: GraveRecoveryTest against remapped Minecraft 1.20.1 classes: retrieved records filtered, actual dimensions, duplicates, malformed records, stale Xaero death exclusion, authoritative empty snapshot, reconnect, new grave at same coordinates, normal waypoint preservation.
- PASS: existing DeathPersistenceTest for non-Forgotten-Graves fallback.
- PASS: dedicated Fabric 1.20.1 server with loader 0.19.5, Fabric API 0.92.7, and user's Forgotten Graves JAR (filename 3.2.26, internal metadata 3.2.25). Actual grave spawn and pickup via Forgotten Graves methods in Overworld and Nether; snapshot preserved the other grave, isolated a second owner, and emptied after both pickups.
- PASS: both retrieved flags persisted to the actual saved Forgotten Graves world NBT.
- Not tested: full modpack, interactive GPU client HUD, real remote client/server packet exchange, or physical portal travel. Client snapshot transitions were exercised by the regression test. Full Gradle/Loom build was not run; binary patch was compiled/remapped and tested as described above.
- Limitations: requires updated Compass on both sides in Forgotten Graves worlds and follows the mod's saved backup limit. Non-retrieval removals that do not mark the backup retrieved are outside this fix.

# beta-2.0.0 tests

- PASS: new and modified classes compiled to Java 17 bytecode, remapped to Minecraft 1.20.1 intermediary, and overlaid onto the validated beta-1.0.0 JAR; ZIP integrity and mod metadata checked.
- PASS: LocatorRegressionTest exercised cardinal bearings, yaw wrapping, four distance sizes, vertical arrow logic, all visibility predicates, horizontal containment for widths 120–600, dimension gating, empty snapshots and disconnection.
- PASS: a dedicated Fabric 1.20.1 server with Forgotten Graves installed loaded the released mod; actual server player entities 50,000 blocks apart produced a locator dot, players in a different dimension did not, crouching and invisibility hid the dot, eight vanilla head/pumpkin disguises hid the dot, spectator eligibility worked, and the gamerule disabled/re-enabled dots.
- PASS: beta-1.0.0 grave snapshot regression still passes using the new binary.
- Not tested: full modpack, an interactive GPU HUD, live multiplayer network exchange, or full Gradle/Loom build. Dot rendering bounds were tested numerically; the actual client layout still needs a visual playtest.
- Differences from Java 1.21.6: white pixel dots on existing compass, no XP-bar takeover, no vanilla waypoint command/styles or transmit/receive attributes. Distance and vertical-arrow rendering adapted to the existing compass.
