# Kits Browser

**Share PvP Bot kits through a public kit library — standalone or alongside PvP Bot and PvP Bot Fabric.**

Kits Browser is a server-side Fabric addon for Minecraft **1.21.11 – 26.4** that connects your server's kits to the kit library at [stepan1411.site/kits](https://stepan1411.site/kits). It includes its own `/kitsbrowser` kit system, so it works on its own — and automatically converts kits from PvP Bot and PvP Bot Fabric.

## Features

- **Always available `/kitsbrowser` command** — standalone kit storage in `config/kitsbrowser/kits.json` using the PvP Bot format.
- **Automatic kit conversion** — kits from `config/pvpbot/kits.json` (PvP Bot and PvP Bot Fabric formats, including SNBT items, armor and offhand) and `config/pvpbot/kits.yml` (PvpBot 4.x Fabric, base64 item NBT) are converted and stored in `config/kitsbrowser/kits.json`. A kit created in PvP Bot Fabric or PvpBot appears in `/kitsbrowser`.
- **PvP Bot integration** — adds `login`, `logout`, `upload`, `download` and `website` to `/pvpbot kit` when PvP Bot is installed.
- **Publish kits** — `/kitsbrowser upload <name>` or `/pvpbot kit upload <name>` with tab completion. The 8-character kit ID is shown in chat.
- **Download kits** — fetch a kit by name or 8-character ID and give it to a player.
- **Web kit library** — browse kits, preview inventories and 3D player skins, read Minecraft-style item tooltips, like kits, copy kit IDs and manage your uploads.

## Commands

`/kitsbrowser` is always available (operator permissions).

| Command | Description |
|---|---|
| `/kitsbrowser list` | Lists all kits (own, converted from PvP Bot and PvP Bot Fabric) |
| `/kitsbrowser sync` | Re-converts kits from `config/pvpbot/kits.json` |
| `/kitsbrowser create <name>` | Saves your current inventory as a kit |
| `/kitsbrowser delete <name>` | Deletes a kit |
| `/kitsbrowser give <player> <kit>` | Gives a kit to a player |
| `/kitsbrowser login` | Prints a login link to connect the server to your account |
| `/kitsbrowser logout` | Signs the server out |
| `/kitsbrowser upload <name>` | Publishes a local kit to the website |
| `/kitsbrowser download <name or ID>` | Downloads a kit from the website and gives it to the player |
| `/kitsbrowser website` | Sends a clickable link to the kit library in chat |

When PvP Bot is installed, `login`, `logout`, `upload`, `download` and `website` are also under `/pvpbot kit`.

## Installation

1. Put these mods into your **server's** `mods/` folder:
   - `kits_browser-1.0.0+<mc version>.jar`
   - Fabric API
   - Optionally PvP Bot or PvP Bot Fabric
2. Restart the server. Kits Browser is server-side only — clients do not need it.
3. Run `/kitsbrowser login`, open the printed link, and sign in on the website (create an account or use Google sign-in).

## Requirements

| | |
|---|---|
| Minecraft | 1.21.11 – 26.4 (Fabric) |
| Loader | Fabric Loader 0.19.3+ |
| Dependencies | Fabric API; PvP Bot / PvP Bot Fabric optional |
| Java | 21 (1.21.11), 25 (26.x) |
| Environment | Server only |

## Links

- Kit library: [stepan1411.site/kits](https://stepan1411.site/kits)
- Source code & issues: [github.com/PvP-bot-infrastructure/Kits-Browser](https://github.com/PvP-bot-infrastructure/Kits-Browser)

## License

All-Rights-Reserved (see `LICENSE`).
