package ru.stepan1411.kits_browser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Standalone kit store in config/kitsbrowser/kits.json using the PvP Bot
 * format. Sync converts kits from PvP Bot and PvP Bot Fabric.
 */
final class KitStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Object LOCK = new Object();
    private static final Map<String, JsonObject> kits = new LinkedHashMap<>();

    private KitStore() {
    }

    static Path ownFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("kitsbrowser").resolve("kits.json");
    }

    private static Path sourceFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("pvpbot").resolve("kits.json");
    }

    static List<String> names(MinecraftServer server) {
        sync(server);
        synchronized (LOCK) {
            List<String> result = new ArrayList<>();
            for (JsonObject kit : kits.values()) {
                result.add(kit.get("name").getAsString());
            }
            return result;
        }
    }

    static JsonObject find(MinecraftServer server, String name) {
        sync(server);
        synchronized (LOCK) {
            JsonObject kit = kits.get(name.toLowerCase(Locale.ROOT));
            return kit == null ? null : kit.deepCopy();
        }
    }

    static boolean put(MinecraftServer server, String name, JsonObject kit) {
        sync(server);
        synchronized (LOCK) {
            kits.put(name.toLowerCase(Locale.ROOT), kit);
            return save();
        }
    }

    static boolean delete(MinecraftServer server, String name) {
        sync(server);
        synchronized (LOCK) {
            String key = name.toLowerCase(Locale.ROOT);
            boolean removed = kits.remove(key) != null;
            if (removed) {
                save();
            }
            if (removeFromSource(name)) {
                removed = true;
            }
            return removed;
        }
    }

    private static boolean removeFromSource(String name) {
        Path source = sourceFile();
        if (!Files.isRegularFile(source)) {
            return false;
        }
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(source, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject()) {
                return false;
            }
            JsonObject root = parsed.getAsJsonObject();
            boolean removed = false;
            if (root.has("kits") && root.get("kits").isJsonObject()) {
                JsonObject stored = root.getAsJsonObject("kits");
                java.util.Iterator<String> it = stored.keySet().iterator();
                while (it.hasNext()) {
                    String key = it.next();
                    JsonElement value = stored.get(key);
                    String kitName = value.isJsonObject() && value.getAsJsonObject().has("name")
                            ? value.getAsJsonObject().get("name").getAsString() : key;
                    if (key.equalsIgnoreCase(name) || kitName.equalsIgnoreCase(name)) {
                        it.remove();
                        removed = true;
                    }
                }
            } else {
                java.util.Iterator<String> it = root.keySet().iterator();
                while (it.hasNext()) {
                    String key = it.next();
                    if (key.equalsIgnoreCase(name)) {
                        it.remove();
                        removed = true;
                    }
                }
            }
            if (removed) {
                Path temp = source.resolveSibling(source.getFileName() + ".tmp");
                Files.writeString(temp, GSON.toJson(root), StandardCharsets.UTF_8);
                Files.move(temp, source, StandardCopyOption.REPLACE_EXISTING);
            }
            return removed;
        } catch (Exception exception) {
            KitsBrowser.LOGGER.warn("Could not update {}: {}", source, exception.getMessage());
            return false;
        }
    }

    /** Converts saved kits from both PvP Bot variants into config/kitsbrowser/kits.json. */
    static int sync(MinecraftServer server) {
        synchronized (LOCK) {
            loadOwn();
            Path source = sourceFile();
            if (!Files.isRegularFile(source)) {
                return 0;
            }
            JsonElement parsed;
            try {
                parsed = JsonParser.parseString(Files.readString(source, StandardCharsets.UTF_8));
            } catch (Exception exception) {
                KitsBrowser.LOGGER.warn("Could not read {}: {}", source, exception.getMessage());
                return 0;
            }
            JsonObject root = parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
            if (root == null) {
                return 0;
            }
            int imported;
            if (root.has("kits") && root.get("kits").isJsonObject()) {
                imported = importPvpBot(root.getAsJsonObject("kits"));
            } else if (server != null) {
                imported = importPvpBotFabric(root, server);
            } else {
                imported = 0;
            }
            if (imported > 0) {
                save();
            }
            return imported;
        }
    }

    private static int importPvpBot(JsonObject source) {
        int changed = 0;
        for (Map.Entry<String, JsonElement> entry : source.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            JsonObject kit = entry.getValue().getAsJsonObject();
            String name = kit.has("name") && !kit.get("name").isJsonNull()
                    ? kit.get("name").getAsString() : entry.getKey();
            name = name.trim();
            if (!name.matches("[A-Za-z0-9_-]{1,32}")) {
                continue;
            }
            JsonArray items = kit.has("items") && kit.get("items").isJsonArray()
                    ? kit.getAsJsonArray("items") : new JsonArray();
            JsonObject converted = new JsonObject();
            converted.addProperty("name", name);
            converted.add("items", items.deepCopy());
            String key = name.toLowerCase(Locale.ROOT);
            if (!converted.equals(kits.get(key))) {
                kits.put(key, converted);
                changed++;
            }
        }
        return changed;
    }

    private static int importPvpBotFabric(JsonObject source, MinecraftServer server) {
        int changed = 0;
        for (Map.Entry<String, JsonElement> entry : source.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            String name = entry.getKey().trim();
            if (!name.matches("[A-Za-z0-9_-]{1,32}")) {
                continue;
            }
            JsonArray items = new JsonArray();
            for (Map.Entry<String, JsonElement> slotEntry : entry.getValue().getAsJsonObject().entrySet()) {
                if (!slotEntry.getValue().isJsonPrimitive() || !slotEntry.getValue().getAsJsonPrimitive().isString()) {
                    continue;
                }
                int slot;
                try {
                    slot = Integer.parseInt(slotEntry.getKey());
                } catch (NumberFormatException ignored) {
                    continue;
                }
                int mapped = mapFabricSlot(slot);
                if (mapped < 0) {
                    continue;
                }
                JsonElement stack = snbtToJson(slotEntry.getValue().getAsString(), server);
                if (stack == null) {
                    continue;
                }
                JsonObject item = new JsonObject();
                item.addProperty("slot", mapped);
                item.add("stack", stack);
                items.add(item);
            }
            if (items.size() == 0) {
                continue;
            }
            JsonObject converted = new JsonObject();
            converted.addProperty("name", name);
            converted.add("items", items);
            String key = name.toLowerCase(Locale.ROOT);
            if (!converted.equals(kits.get(key))) {
                kits.put(key, converted);
                changed++;
            }
        }
        return changed;
    }

    private static int mapFabricSlot(int slot) {
        if (slot >= 0 && slot <= 35) {
            return slot;
        }
        return switch (slot) {
            case 36 -> 103;
            case 37 -> 102;
            case 38 -> 101;
            case 39 -> 100;
            case 40 -> 150;
            default -> -1;
        };
    }

    private static JsonElement snbtToJson(String snbt, MinecraftServer server) {
        try {
            CompoundTag tag = TagParser.parseCompoundFully(snbt);
            ItemStack stack = ItemStack.CODEC.parse(
                    RegistryOps.create(NbtOps.INSTANCE, server.registryAccess()), tag)
                    .result().orElse(ItemStack.EMPTY);
            if (stack.isEmpty()) {
                return null;
            }
            return ItemStack.CODEC.encodeStart(
                    RegistryOps.create(JsonOps.INSTANCE, server.registryAccess()), stack)
                    .result().orElse(null);
        } catch (Exception exception) {
            return null;
        }
    }

    private static void loadOwn() {
        kits.clear();
        Path own = ownFile();
        if (!Files.isRegularFile(own)) {
            return;
        }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(own, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject stored = root.has("kits") && root.get("kits").isJsonObject()
                    ? root.getAsJsonObject("kits") : new JsonObject();
            for (Map.Entry<String, JsonElement> entry : stored.entrySet()) {
                if (!entry.getValue().isJsonObject()) {
                    continue;
                }
                JsonObject kit = entry.getValue().getAsJsonObject();
                if (!kit.has("name") || !kit.has("items") || !kit.get("items").isJsonArray()) {
                    continue;
                }
                kits.put(entry.getKey().toLowerCase(Locale.ROOT), kit.deepCopy());
            }
        } catch (Exception exception) {
            KitsBrowser.LOGGER.warn("Could not read {}: {}", own, exception.getMessage());
        }
    }

    private static boolean save() {
        Path file = ownFile();
        try {
            Files.createDirectories(file.getParent());
            JsonObject root = new JsonObject();
            JsonObject stored = new JsonObject();
            for (JsonObject kit : kits.values()) {
                stored.add(kit.get("name").getAsString(), kit);
            }
            root.add("kits", stored);
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(root), StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (Exception exception) {
            KitsBrowser.LOGGER.warn("Could not save {}: {}", file, exception.getMessage());
            return false;
        }
    }
}
