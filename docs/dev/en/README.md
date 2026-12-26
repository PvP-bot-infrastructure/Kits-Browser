# Architecture

Kits Browser is a server-side Fabric mod (plus a standalone Paper port in a separate
branch) that keeps a local kit store and synchronises it with the kit library at
`stepan1411.site`. It works without any other kit mod and converts kits from PvP Bot,
PvP Bot Fabric and PvpBot 4.x into the PvP Bot JSON format.

```text
┌──────────────────────────────────────────────────────────────┐
│ Minecraft server                                             │
│                                                              │
│ CommandRegistrationCallback / SERVER_STARTING                │
│              │                                               │
│              ▼                                               │
│         KitWebCommands ──────► KitWebClient ──► site HTTP API│
│              │                    ▲                          │
│              │                    │                          │
│              ├──► KitStore ◄──────┘ (kit JSON)               │
│              │      │                                        │
│              │      ├── config/kitsbrowser/kits.json         │
│              │      ├── config/pvpbot/kits.json (JSON/SNBT)  │
│              │      └── config/pvpbot/kits.yml  (PvpBot 4.x) │
│              │              │                                │
│              │              └── NbtBin (b64 NBT -> JSON)      │
│              │                                               │
│              ├──► KitSnapshot ──► ItemStack.CODEC (JSON/NBT) │
│              │                                               │
│              └──► KitWebConfig (session/config JSON)         │
└──────────────────────────────────────────────────────────────┘
```

## Entry point — `KitsBrowser`

`KitsBrowser` implements `ModInitializer`:

- loads `KitWebConfig` from `config/kitsbrowser.json`;
- registers `/kitsbrowser` and, when a `/pvpbot kit` node exists, adds site subcommands
  to it via `CommandRegistrationCallback`;
- on Minecraft versions before 26.4 runs the same idempotent `install` from
  `ServerLifecycleEvents.SERVER_STARTING`, because another mod can register `/pvpbot`
  after Kits Browser's registration callback. On 26.4 the server no longer exposes its
  dispatcher at that point, so `/kitsbrowser` (and `/pvpbot kit` if already present during
  the registration event) is installed only in the callback.

## Commands — `KitWebCommands`

- Builds the `/kitsbrowser` tree: `list`, `sync`, `create`, `delete`, `give`, `login`,
  `logout`, `upload`, `download`, `website`.
- Adds `login`, `logout`, `upload`, `download`, `website` to an existing `/pvpbot kit`
  (or `/pb kit`) node.
- Suggestions for kits call `KitStore.names(server)` and include display tooltips; player
  suggestions list online players with tooltips.
- HTTP calls run in `CompletableFuture.supplyAsync`; results are applied back on the
  server thread (`server.executeIfPossible`). Inventory and config writes happen only on
  the server thread.
- `download` matches a kit by UUID, name or 8-character code, applies it with
  `KitSnapshot.apply` and stores the downloaded kit locally via `KitStore.put`.

## Local store — `KitStore`

- Own file: `config/kitsbrowser/kits.json`, PvP Bot format
  `{"kits":{"Name":{"name":"Name","items":[...]}}}`.
- `sync(server)` reloads the own file, then reads and converts:
  - `config/pvpbot/kits.json` with a `kits` object → PvP Bot JSON;
  - `config/pvpbot/kits.json` raw map → PvP Bot Fabric SNBT (`TagParser`,
    `ItemStack.CODEC` with `NbtOps`/`JsonOps` and the server registry);
  - `config/pvpbot/kits.yml` → PvpBot 4.x YAML via bundled SnakeYAML. Items prefixed
    `b64:` are Base64 compressed NBT; `NbtBin` decodes them and `toJson` converts the NBT
    tree (including `DataVersion`, removed afterwards) into PvP Bot stack JSON, preserving
    `count` and components. Enchantment `levels` wrappers are flattened to the PvP Bot
    map format.
- Slot mapping for PvP Bot Fabric: `0..35` unchanged, `36→103`, `37→102`, `38→101`,
  `39→100`, `40→150`. PvpBot 4.x YAML uses `contents` (0..35), `armour` in Bukkit order
  (boots, leggings, chestplate, helmet → 103, 102, 101, 100) and `offhand` (150).
- `put`, `delete` and `sync` save the own file atomically (`.tmp` then move). `delete`
  also removes the kit from JSON and YAML source files.
- `names`, `find`, `put` and `delete` call `sync` first, so a kit created in another mod is
  picked up as soon as a Kits Browser command or suggestion runs.

## Item conversion — `KitSnapshot` and `NbtBin`

- `KitSnapshot.createFromInventory(name, player)` encodes slots `0..35`, helmet,
  chestplate, leggings, boots and offhand with `ItemStack.CODEC` and `JsonOps`.
- `KitSnapshot.apply(kit, player)` clears the inventory and decodes each PvP Bot stack
  through `ItemStack.CODEC` with `RegistryOps` (`JsonOps`), placing slots and equipment,
  selecting hotbar slot 0 and updating the main hand.
- `NbtBin` is a dependency-free binary NBT reader/writer (gzip supported) used for
  PvpBot 4.x `b64:` items and PvP Bot Fabric YAML items. It preserves NBT numeric types
  and handles compound, list, string, array and scalar tags.

## Networking — `KitWebClient`, `KitWebConfig`

- `KitWebClient` uses Java `HttpClient` against the site: JSON in/out, optional
  `Authorization: Bearer <token>`, `User-Agent: KitsBrowser/<version>`, 20 s timeout.
- Endpoints used: `/api/auth/device` (create and poll login code), `/api/auth/logout`,
  `/api/kits` (upload, search), `/api/kits/{id}/download`.
- `KitWebConfig` stores `site` (default `https://stepan1411.site`), `name` and `token` in
  `config/kitsbrowser.json`. Non-public localhost values are ignored so old dev configs
  still point at the public site. Sessions are issued and revoked on the site; the mod
  keeps only the returned token.

## Version support

The Fabric project uses **Stonecutter** to build Minecraft `1.21.11`, `26.1`, `26.2`,
`26.3` and `26.4` from one source tree. `stonecutter.gradle.kts` replaces the command
argument class names for 26.4, and `KitsBrowser` uses a Stonecutter condition to skip the
`SERVER_STARTING` dispatcher hook on 26.4+. Compiled jars declare compatibility ranges
such as `>=26.4 <26.5` so patch releases use the same jar.

Next: [Building and testing](building.md).
