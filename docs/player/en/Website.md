# Website

The public kit library is available at [stepan1411.site/kits](https://stepan1411.site/kits).
It is used by both the website itself and the in-game mod for account linking, uploading
and downloading.

## Browsing

- **Search** by kit name or author.
- **Sort** by likes, downloads, newest, oldest, name or item count.
- **Kit cards** show the inventory preview, player skin, item count, likes and downloads.
- Hover an item to open a Minecraft-style **tooltip** with enchantments, attributes,
  custom names, potion effects, bundle/shulker contents and the registry ID
  (`F3+H` style).
- The **player model** is rendered in 3D: it follows the cursor, idles, can be dragged to
  rotate 360° and turns back to the front after inactivity.
- Click the author name to open their **player profile** with their uploaded kits.

## Kit IDs

Every kit has an **8-character ID** (letters and digits such as `25XUD6PD`), shown next to
the author on its card:

- **Copy ID** copies the ID to the clipboard and shows the in-game command:
  `/kitsbrowser download 25XUD6PD`.
- `/kitsbrowser download` accepts both the kit name and the 8-character ID.
- `/kitsbrowser upload` prints the new kit's ID in chat after publishing.
- The API accepts the ID anywhere a UUID is accepted (`GET /api/kits/{id}`,
  `/download`, `/edit`, `DELETE`) and search (`?q=<id>`) finds kits by ID.

## Accounts

Sign in with a nickname and password or with Google (if configured on the site).
The account dialog on `/kits` includes:

- **Authorized servers** — servers linked with `/kitsbrowser login`; each can be revoked.
- **My kits** — rename a kit (`POST /api/kits/{id}/edit`) or delete it
  (`DELETE /api/kits/{id}`).
- Profile settings: nickname, password and skin nickname.

## In-game login

```text
/kitsbrowser login
```

1. The command requests a login code from the site and prints a link such as
   `https://stepan1411.site/kits?code=ABCDEF`.
2. Open the link in a browser and sign in (or use Google sign-in).
3. The mod polls the site in the background and receives a session token automatically.
4. The server appears under **Authorized servers** in your website profile.

`/kitsbrowser logout` revokes that session on the site and clears the local token.

## Uploading and downloading

- `/kitsbrowser upload <name>` requires a logged-in server and publishes a local kit.
- `/kitsbrowser download <name or ID>` requires a logged-in server and a player sender;
  it replaces the player's inventory, armour and offhand and saves the kit locally.
- Downloading increments the kit's download counter on the site.
- Likes are managed by clicking the heart button on the website (sign-in required).
