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

All plugin files live in `plugins/KitsBrowser/`:

| File | Purpose |
| --- | --- |
| `kitsbrowser.json` | site address and login session (`site`, `name`, `token`) |
| `kits.json` | local kit store in PvP Bot JSON format |

Source files read during sync:

| File | Source format |
| --- | --- |
| `plugins/pvpbot/kits.json` | PvP Bot JSON / PvP Bot Fabric JSON or SNBT |
| `config/pvpbot/kits.json` | PvP Bot JSON / PvP Bot Fabric JSON or SNBT |
| `plugins/PvpBot/kits.yml` | PvpBot 4.x Paper (`b64:` item NBT) |
| `plugins/pvpbot/kits.yml` | PvpBot 4.x (lowercase folder variant) |
| `config/pvpbot/kits.yml` | PvpBot 4.x (server config folder) |

## Conversion

On every sync:

1. **PvP Bot JSON** (`{"kits": {...}}`) — kit entries are normalised to
   `{name, items}`.
2. **PvP Bot Fabric JSON** — raw maps `{"kit": {"slot": "SNBT"}}` are decoded with
   `Snbt` into JSON stacks. Slots `0..35` stay the same, `36→103` (boots), `37→102`
   (leggings), `38→101` (chestplate), `39→100` (helmet), `40→150` (offhand).
3. **PvpBot 4.x YAML** — `kits.<name>` has:
   - `contents` (36 entries) → slots `0..35`;
   - `armour` in Bukkit order (boots, leggings, chestplate, helmet) → `103`, `102`,
     `101`, `100`;
   - `offhand` → `150`;
   - `b64:` items are Base64 gzip-compressed NBT; `NbtBin` decodes the NBT tree into PvP
     Bot stack JSON, preserving `count` (including plain stackable items with no
     `components`), enchantments and custom names. Enchantment `levels` wrappers are
     flattened to the format the website expects.

Changed kits are written into `plugins/KitsBrowser/kits.json`. Existing own kits are kept;
kit names that exist in a source file are updated to match the source. Converted kits can
be deleted with `/kitsbrowser delete <name>`; Kits Browser also removes them from the
matching JSON/YAML source file.

## Item encoding on 1.20.x and 1.21+

Paper exposes different item serialization APIs depending on the server version:

- **1.21+**: `Bukkit.getUnsafe().serializeItemAsJson` / `deserializeItemFromJson` are
  used via reflection. The plugin adds/removes the `DataVersion` field internally and
  normalises enchantments (`{"levels": ...}` ↔ flat map) and text components
  (`custom_name`, `lore`) between PvP Bot JSON and Paper's codec.
- **1.20.x**: the JSON methods do not exist (and 1.20.5+ changed NBT formats), so the
  plugin falls back to `ItemStack.serializeAsBytes()` / `deserializeBytes()` with
  `NbtBin`:
  - 1.20.6+ component NBT (`id`, `count`, `components`);
  - 1.20.1–1.20.4 legacy item NBT (`id`, `Count`, `tag`) with support for enchantments,
    `stored_enchantments`, `custom_name`, `lore`, `unbreakable`, `damage`, potions and
    `dyed_color`.

## Downloaded kits

`/kitsbrowser download <name or ID>` stores the fetched kit in
`plugins/KitsBrowser/kits.json`, so it is immediately available to `/kitsbrowser list`,
`/kitsbrowser give` and `/kitsbrowser upload`.

## Site configuration

`plugins/KitsBrowser/kitsbrowser.json` is created after login:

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
