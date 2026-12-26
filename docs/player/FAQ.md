# FAQ

## Which Paper versions are supported?

One jar `kits_browser-paper-1.0.0.jar` supports Paper **1.20.1 – 26.4.1** (compiled
against the Paper 1.20.1 API with Java 17 bytecode and `api-version: 1.20`). It has been
tested on Paper 1.20.1, 1.20.4, 1.20.6, 1.21, 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3 and
26.4.1. Older Paper 1.19 and below are not supported.

## The plugin does not load

- Check that you are running Paper (or a compatible fork) 1.20.1 or newer and that the
  jar is in the server's `plugins/` folder.
- The server must run Java 17+ for 1.20.x, Java 21+ for 1.21.x and Java 25 for 26.x.
- Check the server log for a `KitsBrowser` error such as `Unsupported API version`.

## A kit created in PvpBot or PvP Bot does not appear in `/kitsbrowser`

Run `/kitsbrowser sync` or any command that lists kits. Kits Browser reads:

- `plugins/pvpbot/kits.json` and `config/pvpbot/kits.json` for old PvP Bot formats;
- `plugins/PvpBot/kits.yml` (and `plugins/pvpbot/kits.yml`, `config/pvpbot/kits.yml`)
  for PvpBot 4.x.

If the kit is still missing, check the log for `Could not read ...` and make sure the kit
name matches `[A-Za-z0-9_-]{1,32}`. PvpBot stores kit names lowercased in its file.

## Item counts are wrong (for example 1 apple instead of 64)

Update to the latest build. Plain stackable items without components have NBT
`{DataVersion, id, count}`; the converter now recognises modern NBT by `count` as well as
`components`, so `count` is preserved for all imported kits.

## Some item data is lost on 1.20.1–1.20.4

On 1.20.x the plugin converts legacy item NBT (`Count`/`tag`) to PvP Bot JSON. Common
components are supported: enchantments, stored enchantments, custom name, lore,
unbreakable, damage, potions and dyed colour. Complex data such as shulker contents,
bundles and arbitrary `custom_data` may not survive a round trip between 1.20.x and
1.21+.

## A downloaded kit does not appear in `give`

`/kitsbrowser download` saves the kit to `plugins/KitsBrowser/kits.json`, so it appears
in `/kitsbrowser list` and `/kitsbrowser give`. PvpBot 4.x's own `/pvpbot kit give`
reads its own `plugins/PvpBot/kits.yml`, so downloaded kits are not written into
PvpBot's file automatically.

## Login fails or the link does not work

- The server must be able to reach `https://stepan1411.site`.
- Old configs with `site` set to `localhost` are ignored and use the public site.
- Login codes expire after 10 minutes; run `/kitsbrowser login` again.
- Uploads and downloads require a logged-in server (`/kitsbrowser login`).

## Upload/download says "Log in first"

The server has no valid session token. Run `/kitsbrowser login` and finish the browser
sign-in. Tokens last 30 days unless revoked or logged out.

## Local test server

```powershell
.\gradlew.bat runServer
.\gradlew.bat runServer -PpaperMcVersion=1.20.6 -PpaperPort=25566
```

`runServer` prepares `run/`: downloads Paper, accepts the EULA, writes `server.properties`
only if missing, installs the built `kits_browser.jar`, and installs
`PvpBot-<version>.jar` into `run/plugins/PvpBot.jar` when that jar is in the project root
or in the sibling `Kits Browser` folder. To apply a new `-PpaperPort`, delete
`run/server.properties` first.
