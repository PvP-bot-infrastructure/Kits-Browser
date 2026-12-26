# FAQ

## The mod does not load or is missing from `/kitsbrowser`

- Check the Minecraft version and use the matching jar from `versions/<version>/build/libs/`.
  The `26.4` jar covers `26.4.x`, `26.3` covers `26.3.x`, and `1.21.11` covers `1.21.11.x`.
- Make sure **Fabric API** is installed and Fabric Loader is **0.20.1+**.
- Kits Browser is server-side only; install it in the server's `mods/` folder.
- `/kitsbrowser` requires operator permission level (`GAMEMASTERS`).

## A kit created in PvP Bot or PvpBot does not appear in `/kitsbrowser`

Run `/kitsbrowser sync` or any `/kitsbrowser` command that lists kits. Kits Browser reads:

- `config/pvpbot/kits.json` (PvP Bot / PvP Bot Fabric JSON or SNBT);
- `config/pvpbot/kits.yml` (PvpBot 4.x Fabric).

If the kit is still missing, check the server log for a `Could not read ...` warning from
Kits Browser and make sure the kit name matches `[A-Za-z0-9_-]{1,32}`.

## A downloaded kit does not appear in `give`

`/kitsbrowser download` saves the fetched kit to `config/kitsbrowser/kits.json`, so it
appears in `/kitsbrowser list` and `/kitsbrowser give`. PvpBot 4.x's own
`/pvpbot kit give` reads its separate `config/pvpbot/kits.yml`, so downloaded kits are not
automatically written into PvpBot's file.

## The item count is wrong (for example 1 apple instead of 64)

Update to the latest build. Kits Browser converts modern NBT items by reading the
lowercase `count` field even when an item has no `components`; previously plain stackable
items could fall back to the legacy 1.20.x parser and lose their count.

## Login fails or the link does not work

- The site must be reachable from the server, usually `https://stepan1411.site`.
- Old configs with `site` set to `localhost` are ignored and use the public site; edit
  `config/kitsbrowser.json` only if you run a different public backend.
- Check the code has not expired (login codes are valid for 10 minutes) and run
  `/kitsbrowser login` again.
- For uploads/downloads run `/kitsbrowser login` first.

## Upload/download says "Log in first"

The server has no valid session token. Run `/kitsbrowser login` and finish the browser
sign-in. Tokens last 30 days unless revoked or logged out.

## `runServer` in the dev workspace

```powershell
./gradlew :26.3:runServer
```

Before starting, `preparePvpBot` copies `PvpBot-Fabric-4.0.1-26.3.jar` from the project root
into `run/mods/` and removes old `PVP_bot-*.jar` and `herobot-*.jar` dev jars. If the file is
missing, the task logs that PvpBot was not installed; the server still starts without it.

## Where are my files?

- `config/kitsbrowser/kits.json` — local kits in PvP Bot JSON format.
- `config/kitsbrowser.json` — site address and session.
- Server logs contain `KitsBrowser ready. Site: ... Account: ...` on startup.
