# Commands

All commands are subcommands of `/kitsbrowser` and require the permission
`kitsbrowser.admin` (default: op). Tab completion filters names by the text already typed.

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
stores the result in `plugins/KitsBrowser/kits.json`. Sync also runs automatically whenever
a kit command or tab completion needs the kit list.

Supported sources:

| File | Source format |
| --- | --- |
| `plugins/pvpbot/kits.json`, `config/pvpbot/kits.json` (`{"kits": ...}`) | PvP Bot / PvP Bot Fabric JSON |
| `plugins/pvpbot/kits.json`, `config/pvpbot/kits.json` (raw map of slot to SNBT) | PvP Bot Fabric SNBT format |
| `plugins/PvpBot/kits.yml`, `plugins/pvpbot/kits.yml`, `config/pvpbot/kits.yml` | PvpBot 4.x YAML (`b64:` item NBT) |

## create

```text
/kitsbrowser create duel
```

Saves the **current inventory, armour and offhand** of the player running the command as
a kit in `plugins/KitsBrowser/kits.json`. Names must match `[A-Za-z0-9_-]{1,32}`. Item
stacks keep enchantments, custom names and other data components. Only a player can run
this command.

## delete

```text
/kitsbrowser delete duel
```

Deletes the kit from the local store and from the matching JSON/YAML source files when it
came from another plugin's kit file.

## give

```text
/kitsbrowser give Steve duel
```

Gives the named local kit to an online player, replacing their inventory, armour and
offhand. Player names are tab-completed from online players; kit names are tab-completed
from the local store.

## login

```text
/kitsbrowser login
```

Creates a one-time login code, prints a link to the website and waits for you to sign in.
When the browser finishes, the server stores its session token in
`plugins/KitsBrowser/kitsbrowser.json` and reports the account name. The server is also
added to the account's **Authorized servers** list on the website.

## logout

```text
/kitsbrowser logout
```

Revokes the session on the website and clears the local session in
`plugins/KitsBrowser/kitsbrowser.json`.

## upload

```text
/kitsbrowser upload duel
```

Requires login. Publishes the local kit to the website and prints the kit's **8-character
ID**.

## download

```text
/kitsbrowser download duel
/kitsbrowser download A7K2M9QX
```

Requires login and a player sender. Looks the kit up by name, UUID or 8-character ID,
downloads it, gives it to the player and **saves a copy into
`plugins/KitsBrowser/kits.json`**, so it appears in `/kitsbrowser list` and
`/kitsbrowser give`.

## website

```text
/kitsbrowser website
```

Sends a clickable link to the public kit library in chat.

## PvpBot integration

PvpBot 4.x registers its own `/pvpbot` command tree (`/pvpbot kit save`, `give`, ...).
Kits Browser does not modify that plugin's commands; instead it converts PvpBot's
`plugins/PvpBot/kits.yml` into `/kitsbrowser` kits automatically and removes kits from
that file when you use `/kitsbrowser delete`.
