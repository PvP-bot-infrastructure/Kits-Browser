# Commands

All commands require permission level **GAMEMASTER** (operators). `/kitsbrowser` is always
registered, even when no other kit mod is installed. Tab suggestions are filtered by the
text already typed.

```text
/kitsbrowser list
/kitsbrowser sync
/kitsbrowser create <name>
/kitsbrowser delete <name>
/kitsbrowser give <player> <kit>
/kitsbrowser login
/kitsbrowser logout
/kitsbrowser upload <name>
/kitsbrowser download <name or ID>
/kitsbrowser website
```

## list

```text
/kitsbrowser list
/kitsbrowser
```

Runs a sync and lists every kit in the local store (own kits plus everything converted
from PvP Bot, PvP Bot Fabric and PvpBot 4.x).

## sync

```text
/kitsbrowser sync
```

Re-reads the supported source files, converts their kits into PvP Bot JSON format and
stores the result in `config/kitsbrowser/kits.json`. Sync also runs automatically whenever
a kit command or suggestion provider needs the kit list.

Converted kits from these sources are supported:

| File | Source format |
| --- | --- |
| `config/pvpbot/kits.json` (`{"kits": ...}`) | PvP Bot / PvP Bot Fabric JSON |
| `config/pvpbot/kits.json` (raw map of slot to SNBT) | PvP Bot Fabric SNBT format |
| `config/pvpbot/kits.yml` | PvpBot 4.x Fabric YAML (`b64:` item NBT) |

## create

```text
/kitsbrowser create duel
```

Saves the **current inventory, armour and offhand** of the player running the command as
a kit in `config/kitsbrowser/kits.json`. Names must match `[A-Za-z0-9_-]{1,32}`. Item
stacks keep enchantments, custom names and other data components.

Only a player can run this command. The inventory must not be empty.

## delete

```text
/kitsbrowser delete duel
```

Deletes the kit from the local store and from the matching source files (JSON and YAML)
when it came from PvP Bot, PvP Bot Fabric or PvpBot 4.x.

## give

```text
/kitsbrowser give Steve duel
```

Gives the named local kit to an online player, replacing their inventory, armour and
offhand. The player name is tab-completed with display tooltips; kit names are
tab-completed too.

## login

```text
/kitsbrowser login
```

Creates a one-time login code, prints a link to the website and waits for you to sign in.
When the browser finishes, the server stores its session token in
`config/kitsbrowser.json` and reports the account name. The server is also added to the
account's **Authorized servers** list on the website.

## logout

```text
/kitsbrowser logout
```

Revokes the session on the website and clears the local session in
`config/kitsbrowser.json`.

## upload

```text
/kitsbrowser upload duel
```

Requires login. Publishes the local kit to the website and prints the kit's **8-character
ID**. Kit names are tab-completed.

## download

```text
/kitsbrowser download duel
/kitsbrowser download A7K2M9QX
```

Requires login and a player sender. Looks the kit up by name, UUID or 8-character ID,
downloads it, gives it to the player and **saves a copy into `config/kitsbrowser/kits.json`**
so it appears in `/kitsbrowser list` and `/kitsbrowser give <player> <kit>`.

## website

```text
/kitsbrowser website
```

Sends a clickable link to the public kit library in chat.

## PvP Bot integration

When a mod registers a Brigadier `/pvpbot kit` node (PvP Bot and PvP Bot Fabric), Kits
Browser also adds `login`, `logout`, `upload`, `download` and `website` under
`/pvpbot kit` (and `/pb kit`). They behave exactly like their `/kitsbrowser` counterparts.

PvpBot 4.x registers `/pvpbot` as a single command with its own kit subcommands
(`/pvpbot kit save`, `give`, ...). Kits Browser does not replace those; it converts the
kits from PvpBot's `kits.yml` into `/kitsbrowser` instead.
