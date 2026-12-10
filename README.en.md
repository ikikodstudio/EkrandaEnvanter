# Ekranda Envanter

[Türkçe](README.md)

A client-side Fabric mod for Minecraft Java Edition. It shows your inventory, the durability of your armor and held
items, potion effects, your arrow count and the number of empty slots on screen, without opening the inventory.
("Ekranda Envanter" is Turkish for "inventory on screen".)
Simple: few settings, good defaults; panels have no background, only icons and numbers.

![All panels together](docs/ekran-goruntuleri/hepsi-birlikte.png)

*Screenshots were taken with the game in Turkish; the mod is fully translated to English.*

## What it shows

| Panel | Where | What |
|---|---|---|
| **Inventory** | Center of the screen, around the crosshair | The 27 main inventory slots (9×3): item, count, durability bar. Empty slots are not drawn; the crosshair always stays on top. Toggle with **J**. |
| **Armor and hands** | Both sides of the hotbar | Left: main hand, helmet, chestplate. Right: offhand, leggings, boots. Items with durability show a percentage (green / yellow / red), others show their count. At or below the warning threshold the icon blinks red. Empty slots show a faint silhouette. |
| **Potion effects** | Top left | Effect icon, name and level, time left. Last 10 seconds in red, `∞` for infinite effects. |
| **Arrow counter** | Bottom left | While holding a bow or crossbow: every usable arrow (tipped and spectral arrows; fireworks for a crossbow). `∞` in creative mode. |
| **Empty slot counter** | Bottom right | How many inventory slots (hotbar included) are still empty. Red `0` when full. |

![Potion effects](docs/ekran-goruntuleri/iksir-etkileri.png)

## Keys

| Key | Action |
|---|---|
| **J** | Toggle the inventory panel |
| **K** | Open the settings screen |

Keys can be changed in **Options → Controls → Key Binds**, under "Ekranda Envanter".

## Settings (K)

![Settings screen](docs/ekran-goruntuleri/ayar-ekrani.png)

- Turn each panel on or off (armor and hands share one button)
- Warning threshold (durability, 1%–50%; default 10%)
- HUD scale (50%–200%)
- Background opacity (0%–100%; default 0% = no background)
- Hide the game's own effect icons (top right)
- **Move panels…**: layout editor. Drag any panel with the mouse; panels cannot leave the screen.
  "Reset to defaults" moves panels back to their original places. Esc or "Done" saves.

![Layout editor](docs/ekran-goruntuleri/yerlesim-duzenleyici.png)

Background opacity at 50%:

![Background 50%](docs/ekran-goruntuleri/arka-plan-50.png)

Settings are saved to the game's `config/ekrandaenvanter.json`. Panels are positioned relative to the nearest
corner or edge of the screen, so they stay in place when the window size or GUI scale changes.

## Download

**[Release v0.1.0 (GitHub Releases)](https://github.com/ikikodstudio/EkrandaEnvanter/releases/tag/v0.1.0)**: `ekrandaenvanter-0.1.0+mc26.2.jar`
([direct download](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.1.0/ekrandaenvanter-0.1.0+mc26.2.jar))

SHA-256: `cb7c920cd021380fbeb9973d049d8882ebc09e03310a2f9567bc77bcba31d56d`

## Installation

**With the Fabric installer (official Minecraft launcher):**
1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft 26.2 (0.18.4 or newer).
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for 26.2 into your `mods` folder.
3. Put the downloaded `ekrandaenvanter-0.1.0+mc26.2.jar` into your `mods` folder.
4. Start the game with the Fabric profile.

**With the Modrinth App:**
1. Create or open an instance with Minecraft 26.2 and the Fabric loader.
2. Add Fabric API to that instance from the Modrinth App's content search.
3. In the instance's Content section, open the menu next to **Add content**, choose **Add from file** and select the downloaded jar.
4. Launch the instance.

The mod is client-side only. Servers do not need it and it works on multiplayer servers;
it sends nothing to the server and only shows your own inventory.

## Supported versions

| Mod | Minecraft | Loader |
|---|---|---|
| 0.1.0 | 26.2 | Fabric (Fabric API required) |

Support for the other versions from 1.21 to the latest release is planned (v0.2).

## For developers

```sh
./build.sh          # jar → dist/
./test.sh           # language file checks + unit tests + build
./test.sh client    # development client (run/ folder)
./test.sh gametest  # automated client test; screenshots in build/ekran-goruntuleri/
```

Requires Java 25. Detailed plan (Turkish): [PLAN.md](PLAN.md) · Changes: [CHANGELOG.md](CHANGELOG.md)

## License

MIT, see [LICENSE](LICENSE). This mod is not affiliated with Mojang Studios or Microsoft.

## AI note

This mod was made with the help of Claude Code (AI); the idea, design and testing are mine.
