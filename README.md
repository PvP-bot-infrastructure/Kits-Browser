# Kits Browser

A server-side addon for Minecraft **1.21.11 – 26.4 (Fabric)** that connects your server's kits to the public kit library at [stepan1411.site/kits](https://stepan1411.site/kits).

It works **standalone** with its own `/kitsbrowser` kit system and also integrates with **PvP Bot** and **PvP Bot Fabric** when they are installed.

## Features

- **Always available `/kitsbrowser` command** — standalone kit system with its own storage in `config/kitsbrowser/kits.json` in PvP Bot format.
- **Automatic conversion** — every sync converts kits from `config/pvpbot/kits.json` (PvP Bot and PvP Bot Fabric formats) into `config/kitsbrowser/kits.json`, so a kit created in PvP Bot Fabric appears in `/kitsbrowser` automatically.
- **PvP Bot / PvP Bot Fabric integration** — when `/pvpbot kit` is present, Kits Browser adds `login`, `logout`, `upload`, `download` and `website` to it.
- **Publish kits** — upload any local kit by name with tab completion. The 8-character kit ID is shown in chat after upload.
- **Download kits** — fetch a kit by name or 8-character ID from the website and give it to a player.
- **Web kit library** — browse kits, preview inventories and 3D player skins, read Minecraft-style item tooltips, like kits, copy kit IDs and manage your uploads.

## Commands

`/kitsbrowser` is always registered and requires operator permissions (`LEVEL_GAMEMASTERS`).

| Command | Description |
|---|---|
| `/kitsbrowser list` | Lists all kits (own, converted from PvP Bot and PvP Bot Fabric) |
| `/kitsbrowser sync` | Re-converts kits from `config/pvpbot/kits.json` and stores them in `config/kitsbrowser/kits.json` |
| `/kitsbrowser create <name>` | Saves your current inventory as a kit |
| `/kitsbrowser delete <name>` | Deletes a kit |
| `/kitsbrowser give <player> <kit>` | Gives a kit to a player |
| `/kitsbrowser login` | Prints a login link to connect the server to your account |
| `/kitsbrowser logout` | Signs the server out |
| `/kitsbrowser upload <name>` | Publishes a local kit to the website |
| `/kitsbrowser download <name or ID>` | Downloads a kit from the website and gives it to the player |
| `/kitsbrowser website` | Sends a clickable link to the kit library in chat |

When PvP Bot is installed, `login`, `logout`, `upload`, `download` and `website` are also available under `/pvpbot kit` (and `/pb kit`).

## Installation

1. Put these mods into your **server's** `mods/` folder:
   - `kits_browser-1.0.0+<mc version>.jar`
   - Fabric API
   - Optionally PvP Bot or PvP Bot Fabric
2. Restart the server. Kits Browser is server-side only — clients do not need it.
3. Run `/kitsbrowser login`, open the printed link, and sign in on the website (or create an account).

## Kit format

Stored kits use the PvP Bot JSON format:

```json
{"kits":{"MyKit":{"name":"MyKit","items":[{"slot":0,"stack":{"id":"minecraft:diamond_sword","count":1}}]}}}
```

Slots `0..35` are inventory/hotbar, `100..103` are armor, and `150` is the offhand. Kits from PvP Bot Fabric (SNBT item strings and inventory slots `0..40`) are converted automatically, including armor and offhand.

## Building

The project uses [Stonecutter](https://stonecutter.kikugie.dev/) to build all supported Minecraft versions from one source tree.

```powershell
.\gradlew.bat chiseledBuild
```

Jars are written to `versions/<version>/build/libs/kits_browser-1.0.0+<version>.jar` for `1.21.11`, `26.1`, `26.2`, `26.3` and `26.4`.

### Dev server with PvpBot Fabric

`./gradlew :26.3:runServer` runs `preparePvpBot`, which installs `PvpBot-Fabric-4.0.1-26.3.jar` from the project root into `run/mods/` (replacing old PVP Bot / incompatible HeroBot dev jars) before launching the dev server. `./gradlew runServer` uses the active Stonecutter version (26.3).

Compatibility ranges cover patch releases: the `26.4` jar works on `26.4.x`, `26.3` on `26.3.x`, and `1.21.11` on `1.21.11.x`.

## Compatibility

| | |
|---|---|
| Minecraft | 1.21.11 – 26.4 (Fabric) |
| Loader | Fabric Loader ≥ 0.19.3 |
| Fabric API | required |
| Java | 21 (1.21.11), 25 (26.x) |
| Environment | Server |

## Links

- Kit library: [stepan1411.site/kits](https://stepan1411.site/kits)
- Source code: [github.com/PvP-bot-infrastructure/Kits-Browser](https://github.com/PvP-bot-infrastructure/Kits-Browser)

## License

All-Rights-Reserved (see `LICENSE`).
