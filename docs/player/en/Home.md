# Kits Browser for Paper

Kits Browser is a standalone Paper/Spigot plugin that connects your server's kits to the
public kit library at [stepan1411.site/kits](https://stepan1411.site/kits).

One jar (`kits_browser-paper-1.0.0.jar`) supports **Paper 1.20.1 – 26.4.1**. It keeps its
own `/kitsbrowser` kit system and also imports kits from PvP Bot, PvP Bot Fabric JSON
files and **PvpBot 4.x** (`kits.yml`). No other plugin is required.

## Requirements

- Paper (or a compatible fork) **1.20.1 – 26.4.1**, server-side only
- Java 17+ for 1.20.x, Java 21+ for 1.21.x, Java 25 for 26.x
- Permission `kitsbrowser.admin` (operators by default) for `/kitsbrowser`
- Optional: PvpBot 4.x plugin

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
server links itself automatically. `upload` publishes a local kit and prints its
**8-character ID**. `download` accepts a kit name or that ID and stores the kit locally
as well as giving it to you.

## What you can do

- Standalone kit system with `/kitsbrowser`: `list`, `sync`, `create`, `delete`, `give`,
  `login`, `logout`, `upload`, `download`, `website`.
- Store kits in `plugins/KitsBrowser/kits.json` in PvP Bot JSON format.
- Automatically convert kits from:
  - PvP Bot / PvP Bot Fabric JSON files (`plugins/pvpbot/kits.json`,
    `config/pvpbot/kits.json`);
  - PvpBot 4.x `kits.yml` (`plugins/PvpBot/kits.yml`, `plugins/pvpbot/kits.yml`,
    `config/pvpbot/kits.yml`).
- Publish kits to the website and download kits by name or 8-character ID.
- Run a local test server with `./gradlew runServer`; it downloads Paper, installs the
  built plugin and also installs `PvpBot-<version>.jar` when present.

## Documentation

1. [Commands](Commands.md) - every `/kitsbrowser` command.
2. [Kits and storage](Kits.md) - file locations, formats and conversion rules.
3. [Website](Website.md) - the public kit library, accounts, IDs and likes.
4. [FAQ](FAQ.md) - troubleshooting and common questions.

Developer documentation starts at [Architecture](../dev/README.md).
