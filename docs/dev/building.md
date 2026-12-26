# Building and testing

## Requirements

- JDK **25** (Gradle compiles with `--release 21` for 1.21.11 and `--release 25` for 26.x;
  no separate Java 21 toolchain is required)
- Gradle wrapper included in the repository
- Network access to Fabric Maven and Maven Central

## Build all versions

```powershell
.\gradlew.bat chiseledBuild
```

Outputs:

```text
versions/1.21.11/build/libs/kits_browser-1.0.0+1.21.11.jar
versions/26.1/build/libs/kits_browser-1.0.0+26.1.jar
versions/26.2/build/libs/kits_browser-1.0.0+26.2.jar
versions/26.3/build/libs/kits_browser-1.0.0+26.3.jar
versions/26.4/build/libs/kits_browser-1.0.0+26.4.jar
```

A single version can be built with `.\gradlew.bat :26.3:build`.

The version-specific `fabric.mod.json` is generated in
`versions/<version>/build/resources/main/fabric.mod.json` from `stonecutter.properties.toml`:

| Node | `minecraft` dependency | Java |
| --- | --- | --- |
| `1.21.11` | `>=1.21.11 <26.1` | 21 |
| `26.1` | `>=26.1 <26.2` | 25 |
| `26.2` | `~26.2` | 25 |
| `26.3` | `>=26.3 <26.4` | 25 |
| `26.4` | `>=26.4 <26.5` | 25 |

All nodes require Fabric Loader `0.20.1+` and Fabric API from the matching
`stonecutter.properties.toml` entry.

## Running a dev server

```powershell
.\gradlew.bat runServer
.\gradlew.bat :26.3:runServer
.\gradlew.bat :26.3:runClient
```

Bare `runServer`/`runClient` selects the active Stonecutter version (`26.3`). Before
`runServer`/`runClient`, the `preparePvpBot` task runs:

- copies `PvpBot-Fabric-4.0.1-<version>.jar` from the project root into `run/mods/`;
- when that jar exists, removes old `PVP_bot-*.jar` and `herobot-*.jar` files from
  `run/mods/` because the new PvpBot provides `/pvpbot` itself and the old dev jars are
  incompatible with 26.3.

The dev run directory is `run/` (git-ignored), including `run/config/kitsbrowser.json`,
`run/config/kitsbrowser/kits.json` and `run/config/pvpbot/`.

## CI and artifacts

`.github/workflows/build.yml` runs on pushes and pull requests with a matrix over the five
Stonecutter versions. Each job runs `./gradlew :<version>:build` with JDK 25 and uploads
only the main jar (sources excluded) as a separate artifact:

```text
kits-browser-fabric-1.21.11
kits-browser-fabric-26.1
kits-browser-fabric-26.2
kits-browser-fabric-26.3
kits-browser-fabric-26.4
```

## Adding a Minecraft version

1. Add a node to `settings.gradle.kts` (`versions(...)`).
2. Add its properties to `stonecutter.properties.toml` (`mod.mc_compat`,
   `mod.java_version`, `deps.fabric_api`).
3. Add the version to the CI matrix in `.github/workflows/build.yml`.
4. Build with `.\gradlew.bat chiseledBuild` and fix any API differences with a
   `//? if <version> { ... }` block or a replacement in `stonecutter.gradle.kts`.

## Debugging conversion

- `KitStore` logs unreadable `kits.json` / `kits.yml` files with `Could not read ...`.
- The local store is written pretty-printed, so after `/kitsbrowser sync` you can inspect
  `run/config/kitsbrowser/kits.json` and verify slots, `count` and `components`.
- For PvpBot 4.x YAML, `b64:` values are Base64 of gzip-compressed NBT produced by
  `ItemStack.CODEC` (`DataVersion`, `id`, `count`, `components`). `NbtBin` decodes them;
  `stackFromBytes` in Fabric converts the NBT tree to PvP Bot stack JSON.

## Project layout

```text
src/main/java/ru/stepan1411/kits_browser/
  KitsBrowser.java       Mod entry point, command registration
  KitWebCommands.java    /kitsbrowser and /pvpbot kit commands, HTTP flows
  KitStore.java          local store + JSON/SNBT/YAML conversion
  KitSnapshot.java       ItemStack.CODEC JSON/NBT conversion, inventory apply/create
  NbtBin.java            dependency-free binary NBT reader/writer
  KitWebClient.java      HTTP client for stepan1411.site
  KitWebConfig.java      session/config file
src/main/resources/
  fabric.mod.json        expanded per Stonecutter version
  assets/kits_browser/icon.png
```
