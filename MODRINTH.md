# Kits Browser

<p align="center">
  <a href="https://stepan1411.site/kits-browser-paper-docs"><img src="https://wsrv.nl/?url=https%3A%2F%2Fimg.shields.io%2Fbadge%2FRead_Documentation-2ee6c4%3Fstyle%3Dfor-the-badge%26logo%3Dreadthedocs%26logoColor%3Dwhite" alt="Read Documentation"></a>
  <a href="https://github.com/PvP-bot-infrastructure/Kits-Browser/tree/dev-paper"><img src="https://wsrv.nl/?url=https%3A%2F%2Fimg.shields.io%2Fbadge%2FSource_Code-181717%3Fstyle%3Dfor-the-badge%26logo%3Dgithub%26logoColor%3Dwhite" alt="Source Code"></a>
  <a href="https://stepan1411.site/kits"><img src="https://wsrv.nl/?url=https%3A%2F%2Fimg.shields.io%2Fbadge%2FKit_Library-e0715a%3Fstyle%3Dfor-the-badge%26logo%3Dgooglechrome%26logoColor%3Dwhite" alt="Kit Library"></a>
  <a href="https://stepan1411.site/kits-browser-docs"><img src="https://wsrv.nl/?url=https%3A%2F%2Fimg.shields.io%2Fbadge%2FFabric_Docs-f2c879%3Fstyle%3Dfor-the-badge%26logo%3Dfabric%26logoColor%3Dwhite" alt="Fabric Documentation"></a>
  <a href="https://discord.com/invite/89dgfsCby3"><img src="https://wsrv.nl/?url=https%3A%2F%2Fimg.shields.io%2Fbadge%2FDiscord-5865F2%3Fstyle%3Dfor-the-badge%26logo%3Ddiscord%26logoColor%3Dwhite" alt="Discord"></a>
</p>


**Share kits through a public kit library on Paper — one jar for Minecraft 1.20.1 to 26.4.1.**

Kits Browser is a standalone Paper/Spigot plugin that connects your server's kits to the kit library at [stepan1411.site/kits](https://stepan1411.site/kits). It includes its own `/kitsbrowser` kit system and imports kits from PvP Bot, PvP Bot Fabric and PvpBot 4.x. No other plugins are required.

## Screenshots

<img width="1440" height="809" alt="image" src="https://github.com/user-attachments/assets/c85fe50a-884f-4e62-b483-09ba020f62cf" />

<img width="654" height="664" alt="image" src="https://github.com/user-attachments/assets/5484f524-ee08-4086-b2b7-69e49f15e3bf" />

<img width="446" height="683" alt="image" src="https://github.com/user-attachments/assets/621167e2-9fcb-4a0f-9872-7a409f422a6b" />

## Features

- **Standalone `/kitsbrowser` command** — kit storage in `plugins/KitsBrowser/kits.json` using the PvP Bot JSON format.
- **Automatic kit conversion** — reads `plugins/pvpbot/kits.json` / `config/pvpbot/kits.json` (PvP Bot and PvP Bot Fabric formats, including SNBT) and `plugins/PvpBot/kits.yml` / `plugins/pvpbot/kits.yml` / `config/pvpbot/kits.yml` (PvpBot 4.x base64 NBT items). Item counts, enchantments, custom names, armour and offhand are preserved.
- **PvpBot 4.x support** — kits saved by PvpBot (`kits.yml`, including stack counts such as 64 apples) appear in `/kitsbrowser` automatically.
- **Publish kits** — `/kitsbrowser upload <name>` with tab completion. The 8-character kit ID is shown in chat.
- **Download kits** — fetch a kit by name or 8-character ID, give it to a player and store it locally so it appears in `/kitsbrowser give`.
- **Web kit library** — browse kits, preview inventories and 3D player skins, read Minecraft-style item tooltips, like kits, copy kit IDs and manage your uploads.

## Commands

`/kitsbrowser` requires the `kitsbrowser.admin` permission (operators by default).

| Command | Description |
|---|---|
| `/kitsbrowser list` | Lists all kits (own and converted from PvP Bot, PvP Bot Fabric and PvpBot 4.x) |
| `/kitsbrowser sync` | Re-converts kits from JSON and YAML source files into `plugins/KitsBrowser/kits.json` |
| `/kitsbrowser create <name>` | Saves your current inventory as a kit |
| `/kitsbrowser delete <name>` | Deletes a kit |
| `/kitsbrowser give <player> <kit>` | Gives a kit to a player |
| `/kitsbrowser login` | Prints a login link to connect the server to your account |
| `/kitsbrowser logout` | Signs the server out |
| `/kitsbrowser upload <name>` | Publishes a local kit to the website |
| `/kitsbrowser download <name or ID>` | Downloads a kit, gives it to the player and stores it locally |
| `/kitsbrowser website` | Sends a clickable link to the kit library in chat |

## Installation

1. Put `kits_browser-paper-1.0.0.jar` into the server's `plugins/` folder.
2. Restart the server. Kits Browser is server-side only — clients do not need it.
3. Optionally install PvpBot 4.x; its kits are converted automatically.
4. Run `/kitsbrowser login`, open the printed link, and sign in on the website (create an account or use Google sign-in).

## Requirements

| | |
|---|---|
| Server | Paper (or compatible fork) 1.20.1 – 26.4.1 |
| API version | 1.20 (Java 17 bytecode, one jar for all versions) |
| Java | 17 (1.20.x), 21 (1.21.x), 25 (26.x) |
| Dependencies | None required; PvpBot 4.x optional |
| Environment | Server only |

## Links

- Kit library: [stepan1411.site/kits](https://stepan1411.site/kits)
- Source code & issues: [github.com/PvP-bot-infrastructure/Kits-Browser](https://github.com/PvP-bot-infrastructure/Kits-Browser)
- Documentation: [stepan1411.site](https://stepan1411.site/documentation#kits-browser)

## License

All-Rights-Reserved (see `LICENSE`).
