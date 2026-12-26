# Kits Browser — Paper

Standalone Paper/Spigot plugin port of Kits Browser for Minecraft **1.20.1 – 26.4.1** (one jar for all versions).

It provides its own `/kitsbrowser` kit system and connects to the public kit library at [stepan1411.site/kits](https://stepan1411.site/kits). No other plugins are required.

## Commands

`/kitsbrowser` requires `kitsbrowser.admin` (operators by default).

| Command | Description |
|---|---|
| `/kitsbrowser list` | Lists all kits |
| `/kitsbrowser sync` | Converts kits from `plugins/pvpbot/kits.json` / `config/pvpbot/kits.json` into `plugins/KitsBrowser/kits.json` |
| `/kitsbrowser create <name>` | Saves your current inventory as a kit |
| `/kitsbrowser delete <name>` | Deletes a kit |
| `/kitsbrowser give <player> <kit>` | Gives a kit to a player |
| `/kitsbrowser login` | Prints a login link to connect the server to your account |
| `/kitsbrowser logout` | Signs the server out |
| `/kitsbrowser upload <name>` | Publishes a local kit to the website |
| `/kitsbrowser download <name or ID>` | Downloads a kit and gives it to you |
| `/kitsbrowser website` | Sends a clickable link to the kit library in chat |

## Files

- `plugins/KitsBrowser/kitsbrowser.json` — site URL and login session.
- `plugins/KitsBrowser/kits.json` — local kits in PvP Bot JSON format.
- Source kits are read from `plugins/pvpbot/kits.json`, `config/pvpbot/kits.json` (PvP Bot and PvP Bot Fabric formats, including SNBT conversion) and `plugins/PvpBot/kits.yml` (new PvpBot 4.x, base64 item NBT).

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

## License

All-Rights-Reserved (see `LICENSE`).
