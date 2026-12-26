# Kits Browser

<p align="center">
  <a href="https://stepan1411.site/documentation#kits-browser"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fdocumentation%2Freadthedocs_vector.svg&h=56" alt="Read the Documentation"></a>
  <a href="https://github.com/PvP-bot-infrastructure/Kits-Browser"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Favailable%2Fgithub_vector.svg&h=56" alt="GitHub"></a>
  <a href="https://github.com/PvP-bot-infrastructure/PvP-Bot/issues"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fdocumentation%2Fissues_vector.svg&h=56" alt="Issue Tracker"></a>
  <a href="https://stepan1411.site/kits"><img height="56" src="https://github.com/user-attachments/assets/cb8bacf0-af26-4892-b1e5-d5863f34d1d8" alt="Website"></a>
  <a href="https://discord.com/invite/89dgfsCby3"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fsocial%2Fdiscord-plural_vector.svg&h=56" alt="Discord"></a>
</p>

**Share kits through a public kit library — available for Fabric and Paper.**

Kits Browser connects your server's kits to [stepan1411.site/kits](https://stepan1411.site/kits). It includes its own `/kitsbrowser` kit system, works without any other kit plugin/mod, and automatically converts kits from **PvP Bot**, **PvP Bot Fabric** and **PvpBot 4.x**.

Two editions are published in the Files tab:

- **Fabric** — Minecraft **1.21.11 – 26.4**, one jar per Minecraft version.
- **Paper** — Minecraft **1.20.1 – 26.4.1**, one jar for every supported Paper version.

## Screenshots

<img width="1440" height="809" alt="image" src="https://github.com/user-attachments/assets/c85fe50a-884f-4e62-b483-09ba020f62cf" />

<img width="654" height="664" alt="image" src="https://github.com/user-attachments/assets/5484f524-ee08-4086-b2b7-69e49f15e3bf" />

<img width="446" height="683" alt="image" src="https://github.com/user-attachments/assets/621167e2-9fcb-4a0f-9872-7a409f422a6b" />

## Features

- **Standalone `/kitsbrowser` command** — kit storage in PvP Bot JSON format (`config/kitsbrowser/kits.json` on Fabric, `plugins/KitsBrowser/kits.json` on Paper). Works without PvP Bot or any other mod/plugin.
- **Automatic kit conversion** — every sync converts kits from:
  - PvP Bot / PvP Bot Fabric JSON (`config/pvpbot/kits.json` on Fabric; `plugins/pvpbot/kits.json` and `config/pvpbot/kits.json` on Paper), including SNBT items, armour and offhand;
  - **PvpBot 4.x** YAML (`config/pvpbot/kits.yml` on Fabric; `plugins/PvpBot/kits.yml`, `plugins/pvpbot/kits.yml` and `config/pvpbot/kits.yml` on Paper) with base64 NBT items, `contents`, `armour` and `offhand`.
  Item counts (for example 64 apples), enchantments, custom names and components are preserved.
- **PvP Bot integration (Fabric)** — adds `login`, `logout`, `upload`, `download` and `website` to `/pvpbot kit` when PvP Bot / PvP Bot Fabric registers that command tree.
- **PvpBot 4.x support** — kits created with PvpBot's own commands (Fabric or Paper) appear in `/kitsbrowser` automatically.
- **Publish kits** — `/kitsbrowser upload <name>` (or `/pvpbot kit upload <name>` on Fabric with PvP Bot) with tab completion. The 8-character kit ID is shown in chat.
- **Download kits** — fetch a kit by name or 8-character ID, give it to the player and save a local copy so it appears in `/kitsbrowser give`.
- **Web kit library** — browse kits, preview inventories and 3D player skins, read Minecraft-style item tooltips, like kits, copy kit IDs and manage your uploads.

## Commands

`/kitsbrowser` requires operator permissions on Fabric (`LEVEL_GAMEMASTERS`) and `kitsbrowser.admin` (default op) on Paper.

| Command | Description |
|---|---|
| `/kitsbrowser list` | Lists all kits (own and converted from PvP Bot, PvP Bot Fabric and PvpBot 4.x) |
| `/kitsbrowser sync` | Re-converts kits from JSON and YAML source files into the local kit store |
| `/kitsbrowser create <name>` | Saves your current inventory as a kit |
| `/kitsbrowser delete <name>` | Deletes a kit (and removes it from the matching source file) |
| `/kitsbrowser give <player> <kit>` | Gives a kit to a player |
| `/kitsbrowser login` | Prints a login link to connect the server to your account |
| `/kitsbrowser logout` | Signs the server out |
| `/kitsbrowser upload <name>` | Publishes a local kit to the website |
| `/kitsbrowser download <name or ID>` | Downloads a kit, gives it to the player and stores it locally |
| `/kitsbrowser website` | Sends a clickable link to the kit library in chat |

On Fabric, when PvP Bot or PvP Bot Fabric is installed, `login`, `logout`, `upload`, `download` and `website` are also available under `/pvpbot kit` (and `/pb kit`). PvpBot 4.x uses its own `/pvpbot kit` subcommands; its kits are synchronised into `/kitsbrowser`.

## Installation

### Fabric

1. Put these mods into your **server's** `mods/` folder:
   - `kits_browser-1.0.0+<mc version>.jar` (choose the jar for your Minecraft version: `1.21.11`, `26.1`, `26.2`, `26.3` or `26.4`)
   - Fabric API
   - Optionally PvP Bot, PvP Bot Fabric or PvpBot 4.x
2. Restart the server. Kits Browser is server-side only — clients do not need it.
3. Run `/kitsbrowser login`, open the printed link, and sign in on the website.

### Paper

1. Put `kits_browser-paper-1.0.0.jar` into the server's `plugins/` folder.
2. Restart the server. Kits Browser is server-side only — clients do not need it.
3. Optionally install PvpBot 4.x; its kits are converted automatically.
4. Run `/kitsbrowser login`, open the printed link, and sign in on the website.

## Requirements

| | Fabric | Paper |
|---|---|---|
| Minecraft | 1.21.11 – 26.4 | 1.20.1 – 26.4.1 |
| Loader | Fabric Loader 0.20.1+ and Fabric API | Paper 1.20.1+ (or compatible fork), API version 1.20 |
| Java | 21 (1.21.11), 25 (26.x) | 17 (1.20.x), 21 (1.21.x), 25 (26.x) |
| Dependencies | Fabric API; PvP Bot / PvP Bot Fabric / PvpBot 4.x optional | None required; PvpBot 4.x optional |
| Environment | Server only | Server only |

## Kit format

Stored kits use the PvP Bot JSON format:

```json
{"kits":{"MyKit":{"name":"MyKit","items":[{"slot":0,"stack":{"id":"minecraft:diamond_sword","count":1}}]}}}
```

Slots `0..35` are inventory/hotbar, `100..103` are armour (helmet, chestplate, leggings, boots) and `150` is the offhand. Kits from PvP Bot Fabric (SNBT items and slots `0..40`) and PvpBot 4.x (`kits.yml`) are converted automatically.

## Links

- Kit library: [stepan1411.site/kits](https://stepan1411.site/kits)
- Source code & issues: [github.com/PvP-bot-infrastructure/Kits-Browser](https://github.com/PvP-bot-infrastructure/Kits-Browser)
- Documentation: [docs/](docs/README.md)

## License

All-Rights-Reserved (see `LICENSE`).
