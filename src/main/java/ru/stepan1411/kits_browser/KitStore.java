package ru.stepan1411.kits_browser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Standalone kits stored in plugins/KitsBrowser/kits.json (PvP Bot format). */
final class KitStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Object LOCK = new Object();
    private static final Map<String, JsonObject> kits = new LinkedHashMap<>();
    private static Path dataDir;

    private KitStore() {
    }

    static void setDataDir(Path dir) {
        dataDir = dir;
    }

    static Path ownFile() {
        return dataDir.resolve("kits.json");
    }

    private static List<Path> sourceFiles() {
        List<Path> files = new ArrayList<>();
        // Plugin neighbours (plugins/pvpbot/kits.json) and server-root config/pvpbot/kits.json.
        files.add(dataDir.getParent().resolve("pvpbot").resolve("kits.json"));
        Path config = dataDir.getParent().getParent().resolve("config").resolve("pvpbot").resolve("kits.json");
        if (!files.contains(config)) {
            files.add(config);
        }
        return files;
    }

    static List<String> names() {
        sync();
        synchronized (LOCK) {
            List<String> result = new ArrayList<>();
            for (JsonObject kit : kits.values()) {
                result.add(kit.get("name").getAsString());
            }
            return result;
        }
    }

    static JsonObject find(String name) {
        sync();
        synchronized (LOCK) {
            JsonObject kit = kits.get(name.toLowerCase(Locale.ROOT));
            return kit == null ? null : kit.deepCopy();
        }
    }

    static boolean put(String name, JsonObject kit) {
        sync();
        synchronized (LOCK) {
            kits.put(name.toLowerCase(Locale.ROOT), kit);
            return save();
        }
    }

    static boolean delete(String name) {
        sync();
        synchronized (LOCK) {
            String key = name.toLowerCase(Locale.ROOT);
            boolean removed = kits.remove(key) != null;
            if (removed) {
                save();
            }
            for (Path source : sourceFiles()) {
                if (removeFromSource(source, name)) {
                    removed = true;
                }
            }
            return removed;
        }
    }

    static int sync() {
        synchronized (LOCK) {
            loadOwn();
            int changed = 0;
            for (Path source : sourceFiles()) {
                if (!Files.isRegularFile(source)) {
                    continue;
                }
                JsonElement parsed;
                try {
                    parsed = JsonParser.parseString(Files.readString(source, StandardCharsets.UTF_8));
                } catch (Exception exception) {
                    KitsBrowser.instance().getLogger().warning("Could not read " + source + ": " + exception.getMessage());
                    continue;
                }
                if (parsed.isJsonObject()) {
                    JsonObject root = parsed.getAsJsonObject();
                    if (root.has("kits") && root.get("kits").isJsonObject()) {
                        changed += importPvpBot(root.getAsJsonObject("kits"));
                    } else {
                        changed += importPvpBotFabric(root);
                    }
                }
            }
            if (changed > 0) {
                save();
            }
            return changed;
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

    private static int importPvpBotFabric(JsonObject source) {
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
                try {
                    JsonElement stack = Snbt.parse(slotEntry.getValue().getAsString());
                    if (!stack.isJsonObject()) {
                        continue;
                    }
                    JsonObject item = new JsonObject();
                    item.addProperty("slot", mapped);
                    item.add("stack", stack);
                    items.add(item);
                } catch (Exception ignored) {
                    // Invalid SNBT item, skip it.
                }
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

    private static boolean removeFromSource(Path source, String name) {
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
                    if (it.next().equalsIgnoreCase(name)) {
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
            KitsBrowser.instance().getLogger().warning("Could not update " + source + ": " + exception.getMessage());
            return false;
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
            KitsBrowser.instance().getLogger().warning("Could not read " + own + ": " + exception.getMessage());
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
            KitsBrowser.instance().getLogger().warning("Could not save " + file + ": " + exception.getMessage());
            return false;
        }
    }
}
