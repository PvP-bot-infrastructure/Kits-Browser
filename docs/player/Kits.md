# Kits and storage

## Kit format

Kits Browser stores kits in the PvP Bot JSON format:

```json
{
  "kits": {
    "MyKit": {
      "name": "MyKit",
      "items": [
        {
          "slot": 0,
          "stack": {
            "id": "minecraft:diamond_sword",
            "count": 1,
            "components": {
              "minecraft:enchantments": {
                "minecraft:sharpness": 5
              }
            }
          }
        }
      ]
    }
  }
}
```

Slot codes:

| Slots | Meaning |
| --- | --- |
| `0..35` | hotbar and main inventory |
| `100` | helmet |
| `101` | chestplate |
| `102` | leggings |
| `103` | boots |
| `150` | offhand |

## Files

| File | Purpose |
| --- | --- |
| `config/kitsbrowser.json` | site address and login session (`site`, `name`, `token`) |
| `config/kitsbrowser/kits.json` | local kit store in PvP Bot JSON format |
| `config/pvpbot/kits.json` | read-only source for PvP Bot / PvP Bot Fabric JSON or SNBT kits |
| `config/pvpbot/kits.yml` | read-only source for PvpBot 4.x Fabric kits |

## Conversion

On every sync:

1. `config/pvpbot/kits.json` is read.
   - A root `{"kits": {...}}` object is treated as PvP Bot JSON and copied entries are
     normalised to `{name, items}`.
   - A raw object mapping kit names to slot maps (`{"0": "{id:...}"}`) is treated as PvP
     Bot Fabric SNBT. Each SNBT stack is parsed and converted to JSON. Slots `0..35` stay
     the same, `36` → `103` (boots), `37` → `102` (leggings), `38` → `101` (chestplate),
     `39` → `100` (helmet), `40` → `150` (offhand).
2. `config/pvpbot/kits.yml` is read as PvpBot 4.x YAML:
   - `kits.<name>.contents` (36 entries) maps to slots `0..35`;
   - `kits.<name>.armour` (Bukkit order boots, leggings, chestplate, helmet) maps to
     `103`, `102`, `101`, `100`;
   - `kits.<name>.offhand` maps to `150`;
   - `b64:` items are Base64-encoded compressed NBT; they are decoded with the built-in
     NBT reader (`NbtBin`) into PvP Bot stack JSON, preserving item counts and components.
3. Changed kits are written into `config/kitsbrowser/kits.json`. Existing own kits are
   kept; kit names that exist in a source file are updated to match the source.

Converted source kits can also be deleted with `/kitsbrowser delete <name>`; Kits Browser
removes them from the matching JSON/YAML source file as well as from its own store.

## Downloaded kits

`/kitsbrowser download <name or ID>` stores the fetched kit in
`config/kitsbrowser/kits.json` under the kit's name, so it is immediately available to
`/kitsbrowser list`, `/kitsbrowser give` and `/kitsbrowser upload`.

## Site configuration

`config/kitsbrowser.json` is created after login:

```json
{
  "site": "https://stepan1411.site",
  "name": "YourNickname",
  "token": "..."
}
```

- `site` defaults to `https://stepan1411.site`; another public `http(s)` address can be
  set here.
- Old dev configs pointing to `localhost` or `127.0.0.1` are ignored and the public site
  is used instead.
- `name` and `token` are managed by `/kitsbrowser login` and `/kitsbrowser logout`.
