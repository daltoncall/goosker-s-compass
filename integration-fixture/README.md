# Dedicated-server integration fixture

GraveFixture.java is a separate test-only Fabric entrypoint, not part of the distributed mod.
Build it against Minecraft 1.20.1 Yarn, Fabric API and this Compass version.
Use a test mod with main entrypoint GraveFixture, dependencies gooskers_compass and forgottengraves, and a disposable world.
The fixture creates two real graves using Forgotten Graves spawnGrave, invokes retrieveWithInteract, tests owner isolation and independently confirms the active list after each retrieval. It stops the dedicated server after testing and writes TEST_PASS if successful.

## LocatorFixture.java

Separate test-only Fabric entrypoint, with dependency gooskers_compass.
Build against Minecraft 1.20.1 Yarn and Fabric API, and run in a disposable world.
It tests 50,000-block tracking, visibility rules, all vanilla disguises, and gamerule state.
