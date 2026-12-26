# Building and testing

## Requirements

- JDK 17 or newer (the plugin is compiled with `--release 17` against
  `io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT`)
- Gradle wrapper included in the repository
- Network access to PaperMC Maven and Maven Central

## Build

```powershell
.\gradlew.bat build
```

Output: `build/libs/kits_browser-paper-1.0.0.jar` (and `-sources.jar`).

The jar is compiled against the oldest supported Paper API with Java 17 bytecode and
`plugin.yml` `api-version: 1.20`. Paper 1.21+/26.x load it because Paper accepts older API
versions and newer runtimes can run Java 17 bytecode; Paper 1.20.x reject API 1.21+, which
is why the plugin targets 1.20.

## Local Paper server

```powershell
.\gradlew.bat runServer
.\gradlew.bat runServer -PpaperMcVersion=1.21.1 -PpaperPort=25566
```

Tasks:

- `prepareRun` (depends on `jar`): creates `run/`, copies the built plugin to
  `run/plugins/kits_browser.jar`, writes `run/eula.txt` (`eula=true`) and
  `run/server.properties` if missing, downloads `run/paper-<version>.jar` from the Paper
  fill API v3 (`https://fill.papermc.io/v3/projects/paper/versions/<version>/builds`), and
  if a `PvpBot-<version>.jar` exists in this project root or the sibling `Kits Browser`
  folder, installs it as `run/plugins/PvpBot.jar`.
- `runServer` (type `Exec`): runs `java -Xmx1536M -jar paper-<version>.jar --nogui` in
  `run/` with console stdin attached.

Defaults: `paperMcVersion=26.3`, `paperPort=25565`. `run/server.properties` is only
created when missing; delete it to apply a new port.

## CI and artifacts

`.github/workflows/build.yml` runs on pushes and pull requests:

- JDK 17 (`microsoft` distribution)
- `./gradlew build`
- copies `build/libs/kits_browser-paper-*.jar` (sources excluded) into `artifact/`
- uploads a single artifact `kits-browser-paper-1.20.1-26.4.1`

## Manual compatibility testing

The release was tested on real Paper servers for 1.20.1, 1.20.4, 1.20.6, 1.21, 1.21.1,
1.21.11, 26.1.2, 26.2, 26.3 and 26.4.1:

1. start the server with the plugin in `plugins/`;
2. create `plugins/pvpbot/kits.json` or `plugins/PvpBot/kits.yml` with a known kit;
3. run `kitsbrowser list` from the console (RCON) and verify the converted kit appears;
4. inspect `plugins/KitsBrowser/kits.json` to check slots, `count` and `components`.

For the JSON codec path, `KitItems` uses reflection so the same bytecode compiles against
1.20.1 while using `serializeItemAsJson`/`deserializeItemFromJson` on 1.21+.

## Project layout

```text
src/main/java/ru/stepan1411/kits_browser/
  KitsBrowser.java       JavaPlugin entry point
  KitCommands.java       /kitsbrowser executor + tab completer
  KitStore.java          own store + JSON/SNBT/YAML conversion
  KitItems.java          JSON <-> ItemStack, inventory apply/save, 1.20 fallback
  NbtBin.java            dependency-free binary NBT reader/writer
  Snbt.java              SNBT -> JSON parser for old PvP Bot Fabric files
  KitWebClient.java      HTTP client for stepan1411.site
  KitWebConfig.java      session/config file
src/main/resources/
  plugin.yml             command + permission + api-version 1.20
  assets/kits_browser/icon.png
```
