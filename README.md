# Totem Chooser (Fabric, Minecraft 1.21.11, client-side)

Press **G** in game to open a menu of totem icons. The chosen totem is used for the
Totem of Undying in the inventory, in your hand, on the ground and in the pop-up animation.
Only you see it; works on any server.

## Build
Needs Java 21 and Gradle 9.x (or IntelliJ). Then:

    gradle build

The jar appears in `build/libs/` (take the one without `-sources`).
No local setup? Push this folder to a GitHub repo - the Actions workflow builds the jar
(Actions tab -> latest run -> Artifacts).

## Add your own totems
Put PNG files in any folder (16x16 recommended, other sizes are scaled) and run:

    python3 tools/add_totems.py path/to/pngs --clean

File name = totem name (`golden_dragon.png` -> "Golden Dragon"). Rebuild afterwards.

## If the build fails
Version numbers are in `gradle.properties`; compare them with https://fabricmc.net/develop/
for 1.21.11. Send the error text to Claude to get it fixed.
