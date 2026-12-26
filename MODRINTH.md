# Kits Browser

<p align="center">
  <a href="https://stepan1411.site/kits-browser-docs"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fdocumentation%2Freadthedocs_vector.svg&h=56" alt="Read the Documentation"></a>
  <a href="https://github.com/PvP-bot-infrastructure/Kits-Browser/tree/dev-fabric"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Favailable%2Fgithub_vector.svg&h=56" alt="GitHub"></a>
  <a href="https://stepan1411.site/kits"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fdocumentation%2Fwebsite_vector.svg&h=56" alt="Website"></a>
  <a href="https://stepan1411.site/kits-browser-paper-docs"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fsupported%2Fpaper_vector.svg&h=56" alt="Available for Paper"></a>
  <a href="https://discord.com/invite/89dgfsCby3"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fsocial%2Fdiscord-plural_vector.svg&h=56" alt="Discord"></a>
</p>

**Share kits through a public kit library — standalone or alongside PvP Bot, PvP Bot Fabric and PvpBot 4.x.**

Kits Browser is a server-side Fabric addon for Minecraft **1.21.11 – 26.4** that connects your server's kits to the kit library at [stepan1411.site/kits](https://stepan1411.site/kits). It includes its own `/kitsbrowser` kit system, so it works on its own — and automatically converts kits from PvP Bot, PvP Bot Fabric and PvpBot 4.x.

## Screenshots

<img width="1440" height="809" alt="image" src="https://github.com/user-attachments/assets/c85fe50a-884f-4e62-b483-09ba020f62cf" />

<img width="654" height="664" alt="image" src="https://github.com/user-attachments/assets/5484f524-ee08-4086-b2b7-69e49f15e3bf" />

<img width="446" height="683" alt="image" src="https://github.com/user-attachments/assets/621167e2-9fcb-4a0f-9872-7a409f422a6b" />

## Features

- **Always available `/kitsbrowser` command** — standalone kit storage in `config/kitsbrowser/kits.json` using the PvP Bot format.
- **Automatic kit conversion** — kits from `config/pvpbot/kits.json` (PvP Bot and PvP Bot Fabric formats, including SNBT items, armour and offhand) and `config/pvpbot/kits.yml` (PvpBot 4.x Fabric, base64 NBT items) are converted and stored in `config/kitsbrowser/kits.json`. A kit created in PvP Bot Fabric or PvpBot appears in `/kitsbrowser` automatically, with stack counts and components preserved.
- **PvP Bot integration** — adds `login`, `logout`, `upload`, `download` and `website` to `/pvpbot kit` when PvP Bot or PvP Bot Fabric is installed.
- **PvpBot 4.x support** — imports PvpBot's `kits.yml` (contents, armour, offhand) into `/kitsbrowser`.
- **Publish kits** — `/kitsbrowser upload <name>` or `/pvpbot kit upload <name>` with tab completion. The 8-character kit ID is shown in chat.
- **Download kits** — fetch a kit by name or 8-character ID, give it to a player and store it locally so it appears in `/kitsbrowser give`.
- **Web kit library** — browse kits, preview inventories and 3D player skins, read Minecraft-style item tooltips, like kits, copy kit IDs and manage your uploads.

## Commands

`/kitsbrowser` is always available (operator permissions).

| Command | Description |
|---|---|
| `/kitsbrowser list` | Lists all kits (own, converted from PvP Bot, PvP Bot Fabric and PvpBot 4.x) |
| `/kitsbrowser sync` | Re-converts kits from `config/pvpbot/kits.json` and `config/pvpbot/kits.yml` |
| `/kitsbrowser create <name>` | Saves your current inventory as a kit |
| `/kitsbrowser delete <name>` | Deletes a kit |
| `/kitsbrowser give <player> <kit>` | Gives a kit to a player |
| `/kitsbrowser login` | Prints a login link to connect the server to your account |
| `/kitsbrowser logout` | Signs the server out |
| `/kitsbrowser upload <name>` | Publishes a local kit to the website |
| `/kitsbrowser download <name or ID>` | Downloads a kit, gives it to the player and stores it locally |
| `/kitsbrowser website` | Sends a clickable link to the kit library in chat |

When PvP Bot is installed, `login`, `logout`, `upload`, `download` and `website` are also under `/pvpbot kit`.

## Installation

1. Put these mods into your **server's** `mods/` folder:
   - `kits_browser-1.0.0+<mc version>.jar`
   - Fabric API
   - Optionally PvP Bot, PvP Bot Fabric or PvpBot 4.x
2. Restart the server. Kits Browser is server-side only — clients do not need it.
3. Run `/kitsbrowser login`, open the printed link, and sign in on the website (create an account or use Google sign-in).

## Requirements

| | |
|---|---|
| Minecraft | 1.21.11 – 26.4 (Fabric) |
| Loader | Fabric Loader 0.20.1+ |
| Dependencies | Fabric API; PvP Bot / PvP Bot Fabric / PvpBot 4.x optional |
| Java | 21 (1.21.11), 25 (26.x) |
| Environment | Server only |

## Links

- Kit library: [stepan1411.site/kits](https://stepan1411.site/kits)
- Source code & issues: [github.com/PvP-bot-infrastructure/Kits-Browser](https://github.com/PvP-bot-infrastructure/Kits-Browser)
- Documentation: [stepan1411.site](https://stepan1411.site/documentation#kits-browser)

## License

All-Rights-Reserved (see `LICENSE`).
