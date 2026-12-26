# Architecture

Kits Browser for Paper is a single-jar plugin (`io.papermc.paper:paper-api:1.20.1`) that
keeps a local kit store and synchronises it with the kit library at `stepan1411.site`.
The same jar supports Paper 1.20.1 through 26.4.1.

```text
┌──────────────────────────────────────────────────────────────┐
│ Paper server                                                 │
│                                                              │
│ KitsBrowser (JavaPlugin)                                     │
│      │  onEnable: KitWebConfig.load, KitStore.setDataDir     │
│      ▼                                                       │
│ KitCommands (CommandExecutor + TabCompleter)                 │
│      │                     │                                 │
│      │  /kitsbrowser ...    └──► Bukkit async scheduler       │
│      │                           └──► KitWebClient ──► site  │
│      ▼                                                       │
│ KitStore ◄── plugins/pvpbot/kits.json, config/pvpbot/*.json  │
│      │     ◄── plugins/PvpBot/kits.yml, config/pvpbot/*.yml  │
│      │                                                       │
│      ├── plugins/KitsBrowser/kits.json (own store)           │
│      ├── NbtBin (binary NBT for b64 items / 1.20.x items)    │
│      ├── Snbt (old PvP Bot Fabric SNBT parser)               │
│      └── KitItems (JSON <-> ItemStack, inventory apply/save) │
└──────────────────────────────────────────────────────────────┘
```

## Entry point — `KitsBrowser`

`KitsBrowser extends JavaPlugin`:

- creates the data folder (`plugins/KitsBrowser/`)
- loads `KitWebConfig` from `kitsbrowser.json`
- sets `KitStore.setDataDir(dataDir)` (absolute normalized path; `dataDir.parent` is
  `plugins/`, `dataDir.parent.parent` is the server root)
- registers `KitCommands` as executor and tab completer for the `kitsbrowser` command
  declared in `plugin.yml`
- logs `KitsBrowser ready. Site: ... Account: ...`

`plugin.yml` sets `api-version: 1.20`, command permission `kitsbrowser.admin` (default op).

## Commands — `KitCommands`

Implements Bukkit `CommandExecutor` and `TabCompleter` for:

```text
list sync create delete give login logout upload download website
```

- `list`, `sync`, `create`, `delete`, `give` run synchronously on the server thread and
  call `KitStore` / `KitItems`.
- `login`, `logout`, `upload`, `download` perform HTTP calls on
  `Bukkit.getScheduler().runTaskAsynchronously(...)` and apply results back with
  `runTask(...)` (chat messages, config save, kit apply and local save).
- Login polls `/api/auth/device?code=` every 2 seconds (`runTaskLaterAsynchronously`) for
  up to 30 attempts (60 seconds).
- Download searches `/api/kits?sort=likes&q=<query>`, matches UUID, name or 8-character
  code, fetches `/api/kits/{id}/download`, applies the kit to the player, and stores a copy
  in `KitStore` so it appears in `/kitsbrowser give`.
- Messages use Adventure `Component.text(...)`; the website command uses
  `ClickEvent.openUrl(url)`.

## Local store — `KitStore`

- Own file: `plugins/KitsBrowser/kits.json` with `{"kits":{"Name":{"name","items":[...]}}}`.
- `sync()` reloads the own file and then converts all existing sources:
  - JSON files via Gson: PvP Bot `{"kits": ...}` and PvP Bot Fabric raw slot maps (custom
    `Snbt` parser converts SNBT stacks to JSON);
  - YAML files via Bukkit `YamlConfiguration`: PvpBot 4.x `kits.<name>` with `contents`
    (slots 0..35), `armour` (Bukkit order boots/leggings/chestplate/helmet → 103/102/101/100)
    and `offhand` (150). `b64:` values are Base64 compressed NBT decoded by `NbtBin` into
    PvP Bot stack JSON.
- `importPvpBotYaml` calls `KitItems.stackFromBytes`, which recognises modern NBT by
  `components` **or** `count` (so plain stackable items keep their amount) and legacy
  1.20.1 NBT (`Count`/`tag`) otherwise. Enchantment `levels` wrappers and text components
  are normalised to the site/PvP Bot format.
- `put`, `delete` and `sync` save atomically (`.tmp` + move). `delete` also removes the kit
  from JSON and YAML source files.
- `names`, `find`, `put`, `delete` call `sync()` first so external changes are picked up
  immediately.

## Item conversion — `KitItems`, `NbtBin`, `Snbt`

`KitItems` has two paths, chosen at class initialization:

1. **Paper 1.21+ (JSON codec)**: reflection looks up
   `UnsafeValues.serializeItemAsJson(ItemStack)` and
   `UnsafeValues.deserializeItemFromJson(JsonObject)`. `deserializeItemFromJson` requires
   a `DataVersion` field, which is added on input and removed on output. Enchantments are
   tried with the `{"levels":...}` wrapper (1.20.6/1.21.1) and then flat (1.21.11/26.x);
   `custom_name`/`lore` strings are wrapped as JSON text components in both directions.
2. **Paper 1.20.x fallback**: `ItemStack.serializeAsBytes()`/`deserializeBytes()` are
   gzip-compressed NBT. `NbtBin` is a dependency-free binary NBT reader/writer supporting
   gzip, compounds, lists, arrays and all scalar types. Modern component NBT (`id`,
   `count`, `components`) is converted generically to/from JSON; legacy 1.20.1–1.20.4 NBT
   (`id`, `Count`, `tag`) is translated to/from PvP Bot components (enchantments,
   stored enchantments, custom name, lore, unbreakable, damage, potion, dyed colour).

`createFromInventory` reads Bukkit inventory slots 0..35, 36 boots, 37 leggings,
38 chestplate, 39 helmet and 40 offhand into kit slots 0..35, 103, 102, 101, 100 and 150.
`apply` clears the inventory and writes the reverse mapping, sets held item slot 0 and
calls `updateInventory()`.

`Snbt` is a small SNBT parser used only for old PvP Bot Fabric JSON files (not the new
YAML format).

## Networking — `KitWebClient`, `KitWebConfig`

- `KitWebClient` uses `java.net.http.HttpClient` with 20 s timeout, `Accept:
  application/json`, `User-Agent: KitsBrowser/<version>` and optional
  `Authorization: Bearer <token>`.
- `KitWebConfig` stores `site` (default `https://stepan1411.site`), `name`, `token` in
  `kitsbrowser.json`; localhost/127.0.0.1 values are ignored in favour of the public site.

Next: [Building and testing](building.md).
