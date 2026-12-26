package ru.stepan1411.kits_browser;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Handles /kitsbrowser (list, sync, create, delete, give, login, logout, upload, download, website). */
final class KitCommands implements CommandExecutor, TabCompleter {
    private static final List<String> SUBCOMMANDS = List.of(
            "list", "sync", "create", "delete", "give", "login", "logout", "upload", "download", "website");
    private static volatile List<String> remoteKits = List.of();
    private final KitsBrowser plugin;

    KitCommands(KitsBrowser plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            list(sender);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "list" -> list(sender);
            case "sync" -> sync(sender);
            case "create" -> create(sender, args);
            case "delete" -> delete(sender, args);
            case "give" -> give(sender, args);
            case "login" -> login(sender);
            case "logout" -> logout(sender);
            case "upload" -> upload(sender, args);
            case "download" -> download(sender, args);
            case "website" -> website(sender);
            default -> ok(sender, "Usage: /" + label + " <list|sync|create|delete|give|login|logout|upload|download|website>");
        }
        return true;
    }

    private void list(CommandSender sender) {
        KitStore.sync();
        List<String> names = KitStore.names();
        if (names.isEmpty()) {
            ok(sender, "No kits yet. Create one with /kitsbrowser create <name> or /kitsbrowser download <name or ID>.");
        } else {
            ok(sender, "Kits (" + names.size() + "): " + String.join(", ", names));
        }
    }

    private void sync(CommandSender sender) {
        KitStore.sync();
        List<String> names = KitStore.names();
        ok(sender, "Synced kits into " + KitStore.ownFile() + " (" + names.size() + "): " + String.join(", ", names));
    }

    private void create(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            fail(sender, "Only a player can create a kit from their inventory.");
            return;
        }
        if (args.length < 2 || !args[1].matches("[A-Za-z0-9_-]{1,32}")) {
            fail(sender, "Kit name must use 1-32 letters, digits, _ or -.");
            return;
        }
        JsonObject kit = KitItems.createFromInventory(args[1], player);
        int items = kit.getAsJsonArray("items").size();
        if (items == 0) {
            fail(sender, "Your inventory is empty.");
            return;
        }
        KitStore.put(args[1], kit);
        ok(sender, "Created kit " + args[1] + " (" + items + " items) in " + KitStore.ownFile() + ".");
    }

    private void delete(CommandSender sender, String[] args) {
        if (args.length < 2) {
            fail(sender, "Usage: /kitsbrowser delete <name>");
            return;
        }
        if (!KitStore.delete(args[1])) {
            fail(sender, "Kit not found: " + args[1]);
            return;
        }
        ok(sender, "Deleted kit " + args[1] + ".");
    }

    private void give(CommandSender sender, String[] args) {
        if (args.length < 3) {
            fail(sender, "Usage: /kitsbrowser give <player> <kit>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            fail(sender, "Player not found: " + args[1]);
            return;
        }
        String kitName = join(args, 2);
        JsonObject kit = KitStore.find(kitName);
        if (kit == null) {
            fail(sender, "Kit not found: " + kitName);
            return;
        }
        int count = KitItems.apply(kit, target);
        ok(sender, "Gave kit " + kit.get("name").getAsString() + " (" + count + " items) to " + target.getName() + ".");
    }

    private void login(CommandSender sender) {
        String serverName = Bukkit.getServer().getMotd();
        if (serverName == null || serverName.isBlank()) {
            serverName = "Minecraft server";
        }
        final String reported = serverName.strip();
        async(() -> {
            try {
                JsonObject body = new JsonObject();
                body.addProperty("server", reported);
                JsonObject reply = KitWebClient.post(plugin.config().site(), "/api/auth/device", null, body);
                String code = reply.has("code") ? reply.get("code").getAsString() : "";
                String url = reply.has("url") ? reply.get("url").getAsString()
                        : plugin.config().site() + "/kits";
                if (code.isEmpty()) {
                    sync(() -> fail(sender, "The site did not return a login code."));
                    return;
                }
                sync(() -> {
                    ok(sender, "Sign in on the site; the server links itself when you finish:");
                    sender.sendMessage(Component.text(url, NamedTextColor.AQUA)
                            .clickEvent(ClickEvent.openUrl(url)));
                    ok(sender, "Code " + code + " — waiting for the browser…");
                });
                poll(sender, code, 30);
            } catch (KitWebClient.Failure failure) {
                sync(() -> fail(sender, failure.getMessage()));
            }
        });
    }

    private void poll(CommandSender sender, String code, int attemptsLeft) {
        if (attemptsLeft <= 0) {
            sync(() -> fail(sender, "Login timed out. Run /kitsbrowser login again."));
            return;
        }
        Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, () -> {
            try {
                JsonObject reply = KitWebClient.get(plugin.config().site(),
                        "/api/auth/device?code=" + encode(code), null);
                String status = reply.has("status") ? reply.get("status").getAsString() : "pending";
                if ("ok".equals(status)) {
                    String token = reply.has("token") ? reply.get("token").getAsString() : "";
                    String name = reply.has("name") ? reply.get("name").getAsString() : "";
                    if (token.isEmpty()) {
                        sync(() -> fail(sender, "The site returned no token."));
                        return;
                    }
                    plugin.config().session(name, token);
                    sync(() -> ok(sender, "Logged in as " + name + " on " + plugin.config().site() + "."));
                    return;
                }
                if ("expired".equals(status)) {
                    sync(() -> fail(sender, "Login code expired. Run /kitsbrowser login again."));
                    return;
                }
                poll(sender, code, attemptsLeft - 1);
            } catch (KitWebClient.Failure failure) {
                sync(() -> fail(sender, failure.getMessage()));
            }
        }, 40L);
    }

    private void logout(CommandSender sender) {
        if (!plugin.config().loggedIn()) {
            fail(sender, "You are not logged in.");
            return;
        }
        String token = plugin.config().token();
        plugin.config().clear();
        async(() -> {
            try {
                KitWebClient.post(plugin.config().site(), "/api/auth/logout", token, null);
                sync(() -> ok(sender, "Logged out."));
            } catch (KitWebClient.Failure failure) {
                sync(() -> fail(sender, failure.getMessage()));
            }
        });
    }

    private void upload(CommandSender sender, String[] args) {
        if (!plugin.config().loggedIn()) {
            fail(sender, "Log in first: /kitsbrowser login");
            return;
        }
        if (args.length < 2) {
            fail(sender, "Usage: /kitsbrowser upload <name>");
            return;
        }
        JsonObject kit = KitStore.find(args[1]);
        if (kit == null) {
            List<String> available = KitStore.names();
            fail(sender, "No kit '" + args[1] + "'" + (available.isEmpty() ? "." : ". Available: " + String.join(", ", available)));
            return;
        }
        String kitName = kit.get("name").getAsString();
        int items = kit.getAsJsonArray("items").size();
        async(() -> {
            try {
                JsonObject body = new JsonObject();
                body.addProperty("name", kitName);
                body.add("kit", kit);
                JsonObject reply = KitWebClient.post(plugin.config().site(), "/api/kits", plugin.config().token(), body);
                String code = reply.has("code") ? reply.get("code").getAsString() : "";
                refreshRemoteKits();
                sync(() -> ok(sender, "Published kit " + kitName + " (" + items + " items, ID " + code + ") to "
                        + plugin.config().site() + "/kits."));
            } catch (KitWebClient.Failure failure) {
                sync(() -> fail(sender, failure.getMessage()));
            }
        });
    }

    private void download(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            fail(sender, "Only a player can receive a downloaded kit.");
            return;
        }
        if (!plugin.config().loggedIn()) {
            fail(sender, "Log in first: /kitsbrowser login");
            return;
        }
        if (args.length < 2) {
            fail(sender, "Usage: /kitsbrowser download <name or ID>");
            return;
        }
        String query = join(args, 1).trim();
        async(() -> {
            try {
                JsonObject list = KitWebClient.get(plugin.config().site(),
                        "/api/kits?sort=likes&q=" + encode(query), plugin.config().token());
                String id = null;
                JsonElement kits = list.has("kits") ? list.get("kits") : new JsonArray();
                if (kits.isJsonArray()) {
                    for (JsonElement element : kits.getAsJsonArray()) {
                        if (!element.isJsonObject()) {
                            continue;
                        }
                        JsonObject kit = element.getAsJsonObject();
                        String kitId = kit.has("id") ? kit.get("id").getAsString() : "";
                        String kitName = kit.has("name") ? kit.get("name").getAsString() : "";
                        String code = kit.has("code") ? kit.get("code").getAsString() : "";
                        if (kitId.equals(query) || kitName.equalsIgnoreCase(query) || code.equalsIgnoreCase(query)) {
                            id = kitId;
                            break;
                        }
                    }
                }
                if (id == null) {
                    throw new KitWebClient.Failure("kit not found: " + query);
                }
                JsonObject reply = KitWebClient.get(plugin.config().site(),
                        "/api/kits/" + id + "/download", plugin.config().token());
                JsonObject kit = reply.has("kit") && reply.get("kit").isJsonObject()
                        ? reply.getAsJsonObject("kit") : new JsonObject();
                sync(() -> {
                    if (!player.isOnline()) {
                        fail(sender, "You left the server before the kit arrived.");
                        return;
                    }
                    int count = KitItems.apply(kit, player);
                    String name = kit.has("name") ? kit.get("name").getAsString() : query;
                    if (name.matches("[A-Za-z0-9_-]{1,32}")) {
                        JsonObject saved = kit.deepCopy();
                        saved.addProperty("name", name);
                        KitStore.put(name, saved);
                    }
                    ok(sender, "Downloaded kit " + name + " (" + count + " items).");
                });
            } catch (KitWebClient.Failure failure) {
                sync(() -> fail(sender, failure.getMessage()));
            }
        });
    }

    private void website(CommandSender sender) {
        String url = plugin.config().site() + "/kits";
        sender.sendMessage(Component.text(url, NamedTextColor.AQUA)
                .clickEvent(ClickEvent.openUrl(url)));
    }

    private void refreshRemoteKits() {
        try {
            JsonObject reply = KitWebClient.get(plugin.config().site(), "/api/kits?sort=likes", null);
            JsonArray kits = reply.has("kits") && reply.get("kits").isJsonArray()
                    ? reply.getAsJsonArray("kits") : new JsonArray();
            List<String> names = new ArrayList<>();
            for (JsonElement element : kits) {
                if (element.isJsonObject() && element.getAsJsonObject().has("name")) {
                    names.add(element.getAsJsonObject().get("name").getAsString());
                }
            }
            remoteKits = List.copyOf(names);
        } catch (KitWebClient.Failure ignored) {
            // Keep the previous suggestions.
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            for (String sub : SUBCOMMANDS) {
                if (sub.startsWith(prefix)) {
                    result.add(sub);
                }
            }
        } else if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            String prefix = args[1].toLowerCase(Locale.ROOT);
            if (sub.equals("create") || sub.equals("delete") || sub.equals("upload")) {
                suggest(KitStore.names(), prefix, result);
            } else if (sub.equals("give")) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                        result.add(player.getName());
                    }
                }
            } else if (sub.equals("download")) {
                suggest(remoteKits, prefix, result);
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            suggest(KitStore.names(), args[2].toLowerCase(Locale.ROOT), result);
        }
        return result;
    }

    private static void suggest(List<String> names, String prefix, List<String> out) {
        for (String name : names) {
            if (name.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                out.add(name);
            }
        }
    }

    private static String join(String[] args, int from) {
        StringBuilder builder = new StringBuilder();
        for (int i = from; i < args.length; i++) {
            if (i > from) {
                builder.append(' ');
            }
            builder.append(args[i]);
        }
        return builder.toString();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private void async(Runnable task) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
    }

    private void sync(Runnable task) {
        Bukkit.getScheduler().runTask(plugin, task);
    }

    private static void ok(CommandSender sender, String text) {
        sender.sendMessage(Component.text(text, NamedTextColor.WHITE));
    }

    private static void fail(CommandSender sender, String text) {
        sender.sendMessage(Component.text(text, NamedTextColor.RED));
    }
}
