# Ekranda Envanter

[Türkçe](README.md)

A client-side Fabric mod for Minecraft Java Edition (1.21 – 26.4). It shows your inventory, the durability of your armor and held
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

## Download: which file for which Minecraft version?

All files are attached to **[release v0.2.0 (GitHub Releases)](https://github.com/ikikodstudio/EkrandaEnvanter/releases/tag/v0.2.0)**.
Your game version is shown in the launcher; download the matching file from the table. Each file only loads on the
versions in its row (if you pick the wrong one, Fabric tells you when the game starts).

| Minecraft | File | Fabric Loader (minimum) |
|---|---|---|
| 26.4 | [`ekrandaenvanter-0.2.0+mc26.4.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc26.4.jar) | 0.20.0 |
| 26.3 | [`ekrandaenvanter-0.2.0+mc26.3.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc26.3.jar) | 0.19.3 |
| 26.2 | [`ekrandaenvanter-0.2.0+mc26.2.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc26.2.jar) | 0.18.4 |
| 26.1 – 26.1.2 | [`ekrandaenvanter-0.2.0+mc26.1-26.1.2.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc26.1-26.1.2.jar) | 0.18.4 |
| 1.21.11 | [`ekrandaenvanter-0.2.0+mc1.21.11.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21.11.jar) | 0.17.3 |
| 1.21.9 – 1.21.10 | [`ekrandaenvanter-0.2.0+mc1.21.9-1.21.10.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21.9-1.21.10.jar) | 0.17.0 |
| 1.21.6 – 1.21.8 | [`ekrandaenvanter-0.2.0+mc1.21.6-1.21.8.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21.6-1.21.8.jar) | 0.16.13 |
| 1.21.4 – 1.21.5 | [`ekrandaenvanter-0.2.0+mc1.21.4-1.21.5.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21.4-1.21.5.jar) | 0.16.9 |
| 1.21.2 – 1.21.3 | [`ekrandaenvanter-0.2.0+mc1.21.2-1.21.3.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21.2-1.21.3.jar) | 0.16.8 |
| 1.21 – 1.21.1 | [`ekrandaenvanter-0.2.0+mc1.21-1.21.1.jar`](https://github.com/ikikodstudio/EkrandaEnvanter/releases/download/v0.2.0/ekrandaenvanter-0.2.0+mc1.21-1.21.1.jar) | 0.15.11 |

Every version also needs **Fabric API** (the one for your game version).

To verify a download, put the release's `SHA256SUMS.txt` in the same folder and run
(on Windows: compare the output of `certutil -hashfile <file> SHA256` with the line in the file):

```sh
sha256sum -c --ignore-missing SHA256SUMS.txt
```

## Installation

**With the Fabric installer (official Minecraft launcher):**
1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for your Minecraft version.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for the same Minecraft version into your `mods` folder.
3. Put the `ekrandaenvanter-…jar` you downloaded from the table above into your `mods` folder.
4. Start the game with the Fabric profile.

**With the Modrinth App:**
1. Create or open an instance with your Minecraft version and the Fabric loader.
2. Add Fabric API to that instance from the Modrinth App's content search.
3. In the instance's Content section, open the menu next to **Add content**, choose **Add from file** and select the downloaded jar.
4. Launch the instance.

The mod is client-side only. Servers do not need it and it works on multiplayer servers;
it sends nothing to the server and only shows your own inventory.

## For developers

```sh
./build.sh                 # 26.2 jar → dist/
./build.sh all             # jars for every version group → dist/
./test.sh                  # language file checks + unit tests + build
./test.sh client           # development client (run/ folder)
./test.sh gametest [node]  # automated client test; screenshots in build/ekran-goruntuleri/
./test.sh gametest-max <node> [birlikte]  # tests the group's jar on the group's highest Minecraft version
./test.sh gametest-birlikte [node]  # with Ekranda Büyüler 0.2.0 loaded (jar read from ../EkrandaBuyuler/dist/)
./test.sh gorunus <node>   # compares screenshots with v0.2.0 pixel by pixel
./test.sh tum-surumler     # every node, summary table at the end
```

Requires Java 25 (Gradle downloads Java 21 for 1.21.x by itself). Multi-version: [Stonecutter](https://stonecutter.kikugie.dev/).
Detailed plan (Turkish): [PLAN.md](PLAN.md) · Changes: [CHANGELOG.md](CHANGELOG.md)

### For other mods: drawn areas

Since 0.3.0, Ekranda Envanter puts the areas it actually drew in the current frame (open panels and every occupied
inventory slot) into Fabric Loader's `ObjectShare` under the key `ekrandaenvanter:drawn/v1`. The value uses plain
Java types only, so another HUD mod can stay clear of these areas without adding a dependency.
Format, reader rules and an example: [docs/objectshare.md](docs/objectshare.md).

## License

MIT, see [LICENSE](LICENSE). This mod is not affiliated with Mojang Studios or Microsoft.

## AI note

This mod was made with the help of Claude Code (AI); the idea, design and testing are mine.
