# Kits Browser — Paper

Standalone Paper/Spigot plugin port of Kits Browser for Minecraft **1.20.1 – 26.4.1** (one jar for all versions).

It provides its own `/kitsbrowser` kit system, connects to the public kit library at [stepan1411.site/kits](https://stepan1411.site/kits), and imports kits from PvP Bot, PvP Bot Fabric and PvpBot 4.x. No other plugins are required.

![Kits Browser icon](icon.jpg)

## Features

- **Standalone `/kitsbrowser` kit system** — kits are stored in `plugins/KitsBrowser/kits.json` in PvP Bot JSON format.
- **Automatic conversion** — every sync converts:
  - `plugins/pvpbot/kits.json` and `config/pvpbot/kits.json` (PvP Bot JSON and PvP Bot Fabric SNBT formats);
  - `plugins/PvpBot/kits.yml` (and lowercase/config folder variants) from **PvpBot 4.x** with base64 NBT items, `contents`, `armour` and `offhand`.
  Item counts, enchantments, custom names and other components are preserved.
- **PvpBot 4.x support** — kits saved by the PvpBot Paper plugin appear in `/kitsbrowser` (including stack counts such as 64 apples).
- **Publish kits** — upload any local kit by name with tab completion. The 8-character kit ID is shown in chat.
- **Download kits** — fetch a kit by name or 8-character ID, give it to a player and save it locally so it appears in `/kitsbrowser give`.
- **Web kit library** — browse kits, preview inventories and 3D player skins, read Minecraft-style item tooltips, like kits, copy kit IDs and manage your uploads.

## Screenshots

> 📷 **Screenshot placeholder — kit library overview** (`docs/screenshots/kit-library.png`): kit cards, 3D player models, search and sorting.

> 📷 **Screenshot placeholder — kit card and item tooltip** (`docs/screenshots/kit-card.png`): inventory preview and hovered item tooltip.

> 📷 **Screenshot placeholder — player profile and My kits** (`docs/screenshots/account.png`): account dialog with profile, authorized servers and My kits.

> 📷 **Screenshot placeholder — in-game commands** (`docs/screenshots/commands.png`): `/kitsbrowser list`, `give`, `download`.

## Commands

`/kitsbrowser` requires `kitsbrowser.admin` (operators by default).

| Command | Description |
|---|---|
| `/kitsbrowser list` | Lists all kits (own and converted from PvP Bot, PvP Bot Fabric and PvpBot 4.x) |
| `/kitsbrowser sync` | Converts kits from JSON and YAML source files into `plugins/KitsBrowser/kits.json` |
| `/kitsbrowser create <name>` | Saves your current inventory as a kit |
| `/kitsbrowser delete <name>` | Deletes a kit |
| `/kitsbrowser give <player> <kit>` | Gives a kit to a player |
| `/kitsbrowser login` | Prints a login link to connect the server to your account |
| `/kitsbrowser logout` | Signs the server out |
| `/kitsbrowser upload <name>` | Publishes a local kit to the website |
| `/kitsbrowser download <name or ID>` | Downloads a kit, gives it to you and stores it locally |
| `/kitsbrowser website` | Sends a clickable link to the kit library in chat |

## Files

- `plugins/KitsBrowser/kitsbrowser.json` — site URL and login session.
- `plugins/KitsBrowser/kits.json` — local kits in PvP Bot JSON format.
- Source kits are read from `plugins/pvpbot/kits.json`, `config/pvpbot/kits.json` (PvP Bot / PvP Bot Fabric, including SNBT) and `plugins/PvpBot/kits.yml`, `plugins/pvpbot/kits.yml`, `config/pvpbot/kits.yml` (PvpBot 4.x base64 NBT).

## Installation

1. Put `kits_browser-paper-1.0.0.jar` into the server's `plugins/` folder.
2. Restart the server. Kits Browser is server-side only — clients do not need it.
3. Optionally install PvpBot 4.x; its kits are converted automatically.
4. Run `/kitsbrowser login`, open the printed link, and sign in on the website.

## Building

```powershell
.\gradlew.bat build
```

Output: `build/libs/kits_browser-paper-1.0.0.jar` — compiled against the Paper 1.20.1 API with Java 17 bytecode and `api-version: 1.20`, verified on Paper 1.20.1, 1.20.4, 1.20.6, 1.21, 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3 and 26.4.1. On Paper 1.20.x item stacks use legacy NBT conversion; on 1.21+ the Paper JSON item codec is used automatically.

### Local test server

```powershell
.\gradlew.bat runServer
```

`runServer` builds the plugin, downloads Paper, prepares `run/` (`eula.txt`, `server.properties`, plugin jar) and starts the server with console input attached. If `PvpBot-<version>.jar` is present in this project root or the sibling `Kits Browser` folder, it is also installed into `run/plugins/PvpBot.jar`. Options:

```powershell
.\gradlew.bat runServer -PpaperMcVersion=1.21.1 -PpaperPort=25566
```

## Documentation

Full documentation is in [docs/](docs/README.md).

## Compatibility

| | |
|---|---|
| Minecraft | Paper 1.20.1 – 26.4.1 |
| API version | 1.20 |
| Java | 17 (1.20.x), 21 (1.21.x), 25 (26.x) |
| Environment | Server |

## License

All-Rights-Reserved (see `LICENSE`).
