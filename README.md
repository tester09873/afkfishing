# AFK Fishing (Fabric, Minecraft 26.3)

Check your server's rules first. Automatic fishing is banned on many servers.

## Build the JAR with GitHub (no tools to install)
1. Unzip this project.
2. Create a free GitHub account and a new repository.
3. Choose "uploading an existing file" and drag in everything inside the `afkfishing` folder.
4. The `.github` folder is hidden on many computers and may be skipped. If it is,
   use Add file > Create new file, name it `.github/workflows/build.yml`,
   and paste in the contents of that file.
5. Open the Actions tab and wait for "build". If it is green, open it and download
   `afkfishing-jar`. If it is red, copy the error text and send it back for a fix.

## Install in Prism Launcher
1. Select your 26.3 Fabric instance > Edit > Mods.
2. Add Fabric API for 26.3 (Download mods).
3. Add file, then pick `afkfishing-1.0.0.jar` (unzip the download first).
Java 25 is required.

## Controls
- O: toggle AFK fishing
- K: settings menu
Both can be changed in Options > Controls.
F3+P turns off pausing when you alt-tab.

## Settings (saved to config/afkfishing.json)
| Setting | Default | Range |
|---|---|---|
| Fishing delay (after bite) | 300-900 ms | 50-1000 |
| Recast delay | 800-2000 ms | 250-60000 |
| Direction variation | 0 degrees | 0-15 |
| Stop on move message | on, "blocks away" | any text, not case-sensitive |

The mod never walks. It stops on that message, on damage, world change, disconnect,
moving more than 1 block, a nearly broken rod, or 3 failed casts in a row.
It pauses while a menu is open or the rod is not in your main hand.

## Test in single-player
1. New creative world, stand facing water, hold a rod, press O.
2. Wait for several catches. Check the top-left status changes.
3. Open inventory (pauses), close it (resumes). Switch hotbar slot and back.
4. Press O while the line is out: nothing more should be clicked.
5. `/damage @s 1` in survival should stop it.
6. With cheats on, `/tellraw @s "At least 2 blocks away"` should stop it.
7. Change a delay in the menu, restart the game, check it was kept.
