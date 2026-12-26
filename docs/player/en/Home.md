# Kits Browser for players

Kits Browser connects your Fabric server's kits to the public kit library at
[stepan1411.site/kits](https://stepan1411.site/kits).

It works **standalone** with its own `/kitsbrowser` kit system and also integrates with
**PvP Bot**, **PvP Bot Fabric** and **PvpBot 4.x** when they are installed. Kits created
in those mods are converted and shown in `/kitsbrowser` automatically.

## Requirements

- Minecraft **1.21.11 – 26.4** (Fabric), server-side only
- Fabric Loader **0.20.1+** and Fabric API
- Java **21** for 1.21.11, **25** for 26.x
- Permission level **GAMEMASTER** (operators) for `/kitsbrowser`
- Optional: PvP Bot, PvP Bot Fabric or PvpBot 4.x

## Quick start

```text
/kitsbrowser login
/kitsbrowser create duel
/kitsbrowser upload duel
/kitsbrowser download SomeKit
/kitsbrowser give PlayerName duel
/kitsbrowser list
```

`login` prints a link to `https://stepan1411.site/kits?code=...`; sign in there and the
server links itself when the browser finishes. `upload` posts a local kit to the site and
prints its **8-character ID**. `download` accepts a kit name or that ID and stores the kit
locally as well as giving it to you.

## What you can do

- Use `/kitsbrowser` without installing any other kit mod: `list`, `sync`, `create`,
  `delete`, `give`, `login`, `logout`, `upload`, `download`, `website`.
- Keep kits in `config/kitsbrowser/kits.json` in the PvP Bot JSON format.
- Automatically convert kits from:
  - PvP Bot / PvP Bot Fabric JSON (`config/pvpbot/kits.json`);
  - PvpBot 4.x Fabric YAML (`config/pvpbot/kits.yml`).
- Publish local kits to the website and download kits by name or 8-character ID.
- Give kits to online players with `/kitsbrowser give <player> <kit>`.
- When PvP Bot or PvP Bot Fabric is installed, get `login`, `logout`, `upload`,
  `download` and `website` under `/pvpbot kit` as well.
- Run a Fabric dev server that installs PvpBot Fabric automatically with
  `./gradlew :26.3:runServer`.

## Documentation

1. [Commands](Commands.md) - every `/kitsbrowser` command and `/pvpbot kit` additions.
2. [Kits and storage](Kits.md) - file locations, formats and conversion rules.
3. [Website](Website.md) - the public kit library, accounts, IDs and likes.
4. [FAQ](FAQ.md) - troubleshooting and common questions.

Developer documentation starts at [Architecture](../dev/README.md).
