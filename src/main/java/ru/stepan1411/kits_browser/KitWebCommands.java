package ru.stepan1411.kits_browser;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Adds login/logout/upload/download/website to PvP Bot's existing /pvpbot kit
 * command. It attaches to the "kit" node instead of registering a second
 * "pvpbot" root, so both mods share one command tree.
 */
final class KitWebCommands {
    /** Kit names for tab completion, refreshed from the site in the background. */
    private static final AtomicReference<List<String>> REMOTE_KITS = new AtomicReference<>(List.of());
    private static volatile long kitsFetchedAt;

    private KitWebCommands() {
    }

    /**
     * Suggestions must answer synchronously, so the list is cached and only
     * refreshed when it is older than ten seconds.
     */
    private static void refreshRemoteKits(KitWebConfig config) {
        long now = System.currentTimeMillis();
        if (now - kitsFetchedAt < 10_000L) {
            return;
        }
        kitsFetchedAt = now;
        CompletableFuture.supplyAsync(() -> {
            try {
                return KitWebClient.get(config.site(), "/api/kits?sort=likes", null);
            } catch (KitWebClient.Failure failure) {
                kitsFetchedAt = 0L;
                return null;
            }
        }).thenAccept(reply -> {
            if (reply == null) {
                return;
            }
            JsonArray kits = reply.has("kits") && reply.get("kits").isJsonArray()
                    ? reply.getAsJsonArray("kits") : new JsonArray();
            List<String> names = new ArrayList<>();
            for (JsonElement element : kits) {
                if (element.isJsonObject() && element.getAsJsonObject().has("name")) {
                    names.add(element.getAsJsonObject().get("name").getAsString());
                }
            }
            List<String> refreshed = List.copyOf(names);
            if (!refreshed.equals(REMOTE_KITS.get())) {
                KitsBrowser.LOGGER.info("Kit suggestions: {} kit(s) from {}.", refreshed.size(), config.site());
            }
            REMOTE_KITS.set(refreshed);
        });
    }

    /** Always installs /kitsbrowser; also extends /pvpbot kit when PvP Bot is present. */
    static boolean install(CommandDispatcher<CommandSourceStack> dispatcher, KitWebConfig config) {
        boolean added = false;
        CommandNode<CommandSourceStack> kit = findKitNode(dispatcher);
        if (kit != null) {
            added |= add(kit, Commands.literal("login")
                    .executes(context -> login(context, config)).build());
            added |= add(kit, Commands.literal("logout").executes(context -> logout(context, config)).build());
            added |= add(kit, uploadNode(config));
            added |= add(kit, downloadNode(config));
            added |= add(kit, Commands.literal("website").executes(KitWebCommands::website).build());
        }
        CommandNode<CommandSourceStack> root = dispatcher.getRoot().getChild("kitsbrowser");
        if (root == null) {
            root = Commands.literal("kitsbrowser")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .executes(KitWebCommands::listKits)
                    .build();
            dispatcher.getRoot().addChild(root);
            added = true;
        }
        added |= add(root, Commands.literal("login")
                .executes(context -> login(context, config)).build());
        added |= add(root, Commands.literal("logout").executes(context -> logout(context, config)).build());
        added |= add(root, uploadNode(config));
        added |= add(root, downloadNode(config));
        added |= add(root, Commands.literal("website").executes(KitWebCommands::website).build());
        added |= add(root, Commands.literal("list").executes(KitWebCommands::listKits).build());
        added |= add(root, Commands.literal("sync").executes(KitWebCommands::syncKits).build());
        added |= add(root, Commands.literal("create")
                .then(Commands.argument("name", StringArgumentType.word())
                        .executes(KitWebCommands::createKit))
                .build());
        added |= add(root, Commands.literal("delete")
                .then(Commands.argument("name", StringArgumentType.word())
                        .suggests((context, builder) -> suggestLocalKits(context, builder))
                        .executes(KitWebCommands::deleteKit))
                .build());
        added |= add(root, Commands.literal("give")
                .then(Commands.argument("player", StringArgumentType.word())
                        .suggests(KitWebCommands::suggestPlayers)
                        .then(Commands.argument("kit", StringArgumentType.greedyString())
                                .suggests((context, builder) -> suggestLocalKits(context, builder))
                                .executes(KitWebCommands::giveKit)))
                .build());
        if (added) {
            KitsBrowser.LOGGER.info("/kitsbrowser ready{}",
                    kit == null ? " (standalone)" : " (+ /pvpbot kit)");
        }
        refreshRemoteKits(config);
        return true;
    }

    private static CommandNode<CommandSourceStack> uploadNode(KitWebConfig config) {
        return Commands.literal("upload")
                .then(Commands.argument("name", StringArgumentType.word())
                        .suggests((context, builder) -> suggestLocalKits(context, builder))
                        .executes(context -> upload(context, config)))
                .build();
    }

    private static CommandNode<CommandSourceStack> downloadNode(KitWebConfig config) {
        return Commands.literal("download")
                .then(Commands.argument("kit", StringArgumentType.greedyString())
                        .suggests((context, builder) -> {
                            refreshRemoteKits(config);
                            String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
                            for (String name : REMOTE_KITS.get()) {
                                if (remaining.isEmpty()
                                        || name.toLowerCase(Locale.ROOT).contains(remaining)) {
                                    builder.suggest(name, Component.literal("Kit: " + name));
                                }
                            }
                            return builder.buildFuture();
                        })
                        .executes(context -> download(context, config)))
                .build();
    }

    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestLocalKits(
            CommandContext<CommandSourceStack> context, com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String name : KitStore.names(context.getSource().getServer())) {
            if (remaining.isEmpty() || name.toLowerCase(Locale.ROOT).contains(remaining)) {
                builder.suggest(name, Component.literal("Kit: " + name));
            }
        }
        return builder.buildFuture();
    }

    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            CommandContext<CommandSourceStack> context, com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
            String name = player.getScoreboardName();
            if (remaining.isEmpty() || name.toLowerCase(Locale.ROOT).contains(remaining)) {
                builder.suggest(name, Component.literal("Player: " + name));
            }
        }
        return builder.buildFuture();
    }

    /** Idempotent: install runs from the command event and again at server start. */
    private static boolean add(CommandNode<CommandSourceStack> kit, CommandNode<CommandSourceStack> node) {
        for (CommandNode<CommandSourceStack> existing : kit.getChildren()) {
            if (existing.getName().equals(node.getName())) {
                return false;
            }
        }
        kit.addChild(node);
        return true;
    }

    private static CommandNode<CommandSourceStack> findKitNode(CommandDispatcher<CommandSourceStack> dispatcher) {
        for (CommandNode<CommandSourceStack> root : dispatcher.getRoot().getChildren()) {
            if (!"pvpbot".equals(root.getName()) && !"pb".equals(root.getName())) {
                continue;
            }
            for (CommandNode<CommandSourceStack> child : root.getChildren()) {
                if ("kit".equals(child.getName())) {
                    return child;
                }
            }
        }
        return null;
    }

    private static int login(CommandContext<CommandSourceStack> context, KitWebConfig config) {
        CommandSourceStack source = context.getSource();
        MinecraftServer server = source.getServer();
        // Sent to the site so the account's "Authorized servers" list can name this server.
        String motd = server.getMotd();
        String serverName = motd == null ? "" : motd.strip();
        if (serverName.isEmpty()) {
            serverName = "Minecraft server";
        }
        if (serverName.length() > 64) {
            serverName = serverName.substring(0, 64);
        }
        final String reportedName = serverName;
        CompletableFuture.supplyAsync(() -> {
            try {
                JsonObject body = new JsonObject();
                body.addProperty("server", reportedName);
                return KitWebClient.post(config.site(), "/api/auth/device", null, body);
            } catch (KitWebClient.Failure failure) {
                throw new CompletionException(new KitWebClient.Failure(failure.getMessage()));
            }
        }).whenComplete((reply, error) -> server.executeIfPossible(() -> {
            if (error != null) {
                failure(source, reason(error));
                return;
            }
            String code = reply.has("code") ? reply.get("code").getAsString() : "";
            String url = reply.has("url") ? reply.get("url").getAsString() : config.site() + "/kits";
            if (code.isEmpty()) {
                failure(source, "The site did not return a login code.");
                return;
            }
            success(source, "Sign in on the site; the server links itself when you finish:");
            Component link = Component.literal(url).withStyle(style -> style
                    .withColor(ChatFormatting.AQUA)
                    .withUnderlined(true)
                    .withClickEvent(new ClickEvent.OpenUrl(URI.create(url))));
            source.sendSuccess(() -> link, false);
            success(source, "Code " + code + " — waiting for the browser…");
            poll(source, config, code, 60);
        }));
        return 1;
    }

    /** Asks the site every two seconds whether the browser finished signing in. */
    private static void poll(CommandSourceStack source, KitWebConfig config, String code, int attemptsLeft) {
        if (attemptsLeft <= 0) {
            failure(source, "Login timed out. Run /pvpbot kit login again.");
            return;
        }
        MinecraftServer server = source.getServer();
        CompletableFuture.supplyAsync(() -> {
            try {
                return KitWebClient.get(config.site(), "/api/auth/device?code=" + code, null);
            } catch (KitWebClient.Failure failure) {
                throw new CompletionException(new KitWebClient.Failure(failure.getMessage()));
            }
        }, CompletableFuture.delayedExecutor(2, TimeUnit.SECONDS)).whenComplete((reply, error) ->
                server.executeIfPossible(() -> {
                    if (error != null) {
                        failure(source, reason(error));
                        return;
                    }
                    String status = reply.has("status") ? reply.get("status").getAsString() : "pending";
                    if ("ok".equals(status)) {
                        String token = reply.has("token") ? reply.get("token").getAsString() : "";
                        String name = reply.has("name") ? reply.get("name").getAsString() : "";
                        if (token.isEmpty()) {
                            failure(source, "The site returned no token.");
                            return;
                        }
                        config.session(name, token);
                        success(source, "Logged in as " + name + " on " + config.site() + ".");
                        return;
                    }
                    if ("expired".equals(status)) {
                        failure(source, "Login code expired. Run /pvpbot kit login again.");
                        return;
                    }
                    poll(source, config, code, attemptsLeft - 1);
                }));
    }

    private static int logout(CommandContext<CommandSourceStack> context, KitWebConfig config) {
        if (!config.loggedIn()) {
            failure(context.getSource(), "You are not logged in.");
            return 0;
        }
        String token = config.token();
        config.clear();
        async(context.getSource(), () -> {
            KitWebClient.post(config.site(), "/api/auth/logout", token, null);
            return "";
        }, ignored -> "Logged out.");
        return 1;
    }

    private static int upload(CommandContext<CommandSourceStack> context, KitWebConfig config) {
        CommandSourceStack source = context.getSource();
        String name = StringArgumentType.getString(context, "name");
        if (!config.loggedIn()) {
            failure(source, "Log in first: /pvpbot kit login");
            return 0;
        }
        MinecraftServer server = source.getServer();
        JsonObject kit = KitStore.find(server, name);
        if (kit == null) {
            List<String> available = KitStore.names(server);
            failure(source, "No kit '" + name + "' in " + KitStore.ownFile()
                    + (available.isEmpty()
                    ? ". Create one with /kitsbrowser create <name>."
                    : ". Available: " + String.join(", ", available)));
            return 0;
        }
        String kitName = kit.get("name").getAsString();
        int items = kit.getAsJsonArray("items").size();
        if (items == 0) {
            failure(source, "Kit '" + kitName + "' has no items.");
            return 0;
        }
        async(source, () -> {
            JsonObject body = new JsonObject();
            body.addProperty("name", kitName);
            body.add("kit", kit);
            JsonObject reply = KitWebClient.post(config.site(), "/api/kits", config.token(), body);
            if (reply.has("code")) {
                return reply.get("code").getAsString();
            }
            return reply.has("id") ? reply.get("id").getAsString() : "";
        }, code -> {
            kitsFetchedAt = 0L;
            refreshRemoteKits(config);
            return "Published kit " + kitName + " (" + items + " items, ID " + code + ") to "
                    + config.site() + "/kits.";
        });
        return 1;
    }

    private static int listKits(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        MinecraftServer server = source.getServer();
        KitStore.sync(server);
        List<String> names = KitStore.names(server);
        if (names.isEmpty()) {
            success(source, "No kits yet. Create one with /kitsbrowser create <name> or /kitsbrowser download <name or ID>.");
        } else {
            success(source, "Kits (" + names.size() + "): " + String.join(", ", names));
        }
        return names.isEmpty() ? 0 : 1;
    }

    private static int syncKits(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        MinecraftServer server = source.getServer();
        KitStore.sync(server);
        List<String> names = KitStore.names(server);
        success(source, "Synced kits from PvP Bot / PvP Bot Fabric. Stored in " + KitStore.ownFile()
                + " (" + names.size() + "): " + String.join(", ", names));
        return 1;
    }

    private static int createKit(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            failure(source, "Only a player can create a kit from their inventory.");
            return 0;
        }
        String name = StringArgumentType.getString(context, "name").trim();
        if (!name.matches("[A-Za-z0-9_-]{1,32}")) {
            failure(source, "Kit name must use 1-32 letters, digits, _ or -.");
            return 0;
        }
        JsonObject kit = KitSnapshot.createFromInventory(name, player);
        int items = kit.getAsJsonArray("items").size();
        if (items == 0) {
            failure(source, "Your inventory is empty.");
            return 0;
        }
        KitStore.put(source.getServer(), name, kit);
        success(source, "Created kit " + name + " (" + items + " items) in " + KitStore.ownFile() + ".");
        return 1;
    }

    private static int deleteKit(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String name = StringArgumentType.getString(context, "name").trim();
        if (!KitStore.delete(source.getServer(), name)) {
            failure(source, "Kit not found: " + name);
            return 0;
        }
        success(source, "Deleted kit " + name + " from " + KitStore.ownFile() + ".");
        return 1;
    }

    private static int giveKit(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        MinecraftServer server = source.getServer();
        String playerName = StringArgumentType.getString(context, "player");
        String kitName = StringArgumentType.getString(context, "kit").trim();
        ServerPlayer target = server.getPlayerList().getPlayerByName(playerName);
        if (target == null) {
            failure(source, "Player not found: " + playerName);
            return 0;
        }
        JsonObject kit = KitStore.find(server, kitName);
        if (kit == null) {
            failure(source, "Kit not found: " + kitName);
            return 0;
        }
        int count = KitSnapshot.apply(kit, target);
        success(source, "Gave kit " + kit.get("name").getAsString() + " (" + count + " items) to " + target.getScoreboardName() + ".");
        return 1;
    }

    private static int download(CommandContext<CommandSourceStack> context, KitWebConfig config) {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            failure(source, "Only a player can receive a downloaded kit.");
            return 0;
        }
        if (!config.loggedIn()) {
            failure(source, "Log in first: /pvpbot kit login <name> <password>");
            return 0;
        }
        String query = StringArgumentType.getString(context, "kit").trim();
        UUID uuid = player.getUUID();
        async(source, () -> {
            JsonObject list = KitWebClient.get(config.site(),
                    "/api/kits?sort=likes&q=" + encode(query), config.token());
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
                    String kitCode = kit.has("code") ? kit.get("code").getAsString() : "";
                    if (kitId.equals(query) || kitName.equalsIgnoreCase(query) || kitCode.equalsIgnoreCase(query)) {
                        id = kitId;
                        break;
                    }
                }
            }
            if (id == null) {
                throw new KitWebClient.Failure("kit not found: " + query);
            }
            return KitWebClient.get(config.site(), "/api/kits/" + id + "/download", config.token());
        }, reply -> {
            JsonObject kit = reply.has("kit") && reply.get("kit").isJsonObject()
                    ? reply.getAsJsonObject("kit") : new JsonObject();
            ServerPlayer target = source.getServer().getPlayerList().getPlayer(uuid);
            if (target == null) {
                throw new KitWebClient.Failure("you left the server before the kit arrived");
            }
            int count = KitSnapshot.apply(kit, target);
            String name = kit.has("name") ? kit.get("name").getAsString() : query;
            if (name.matches("[A-Za-z0-9_-]{1,32}")) {
                JsonObject saved = kit.deepCopy();
                saved.addProperty("name", name);
                KitStore.put(source.getServer(), name, saved);
            }
            return "Downloaded kit " + name + " (" + count + " items).";
        });
        return 1;
    }

    private static int website(CommandContext<CommandSourceStack> context) {
        String url = KitsBrowser.CONFIG.site() + "/kits";
        Component link = Component.literal(url).withStyle(style -> style
                .withColor(ChatFormatting.AQUA)
                .withClickEvent(new ClickEvent.OpenUrl(URI.create(url))));
        context.getSource().sendSuccess(() -> link, false);
        return 1;
    }

    private static String encode(String value) {
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
    }

    private interface Work<T> {
        T run() throws Exception;
    }

    private interface ServerStep<T> {
        String apply(T value) throws Exception;
    }

    private record Outcome<T>(T value, String error) {
    }

    /**
     * Runs the HTTP call off the server thread, then applies the result back on
     * it: inventories and config writes must not move between threads.
     */
    private static <T> void async(CommandSourceStack source, Work<T> work, ServerStep<T> onServer) {
        MinecraftServer server = source.getServer();
        CompletableFuture.supplyAsync(() -> {
            try {
                return new Outcome<>(work.run(), null);
            } catch (Exception exception) {
                return new Outcome<T>(null, reason(exception));
            }
        }).thenAccept(outcome -> server.executeIfPossible(() -> {
            if (outcome.error() != null) {
                failure(source, outcome.error());
                return;
            }
            try {
                success(source, onServer.apply(outcome.value()));
            } catch (Exception exception) {
                failure(source, reason(exception));
            }
        }));
    }

    private static String reason(Throwable exception) {
        Throwable cause = exception instanceof CompletionException && exception.getCause() != null
                ? exception.getCause() : exception;
        String message = cause.getMessage();
        return message == null || message.isBlank() ? cause.getClass().getSimpleName() : message;
    }

    private static void success(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal(text).withStyle(ChatFormatting.WHITE), false);
    }

    private static void failure(CommandSourceStack source, String text) {
        source.sendFailure(Component.literal(text).withStyle(ChatFormatting.RED));
    }
}
