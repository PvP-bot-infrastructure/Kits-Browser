package ru.stepan1411.kits_browser;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The kits PvP Bot already keeps on disk: config/pvpbot/kits.json, shaped
 * {@code {"kits": {"Name": {"name": "...", "items": [...]}}}}. Uploading takes
 * a kit from here, so nothing has to be equipped in a player's inventory.
 */
final class KitLocal {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("pvpbot").resolve("kits.json").toAbsolutePath().normalize();
    private static final long CACHE_MS = 2_000L;

    private static List<String> names = List.of();
    private static Map<String, JsonObject> kits = Map.of();
    private static long readAt;

    private KitLocal() {
    }

    static Path file() {
        return FILE;
    }

    static List<String> names() {
        reload();
        return names;
    }

    /** The kit under its lower-case name, normalized to {name, items}. */
    static JsonObject find(String name) {
        reload();
        return kits.get(name.toLowerCase(Locale.ROOT));
    }

    private static void reload() {
        long now = System.currentTimeMillis();
        if (now - readAt < CACHE_MS) {
            return;
        }
        readAt = now;
        if (!Files.isRegularFile(FILE)) {
            names = List.of();
            kits = Map.of();
            return;
        }
        try {
            JsonObject root = JsonParser.parseString(
                    Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject stored = root.has("kits") && root.get("kits").isJsonObject()
                    ? root.getAsJsonObject("kits") : new JsonObject();
            Map<String, JsonObject> index = new LinkedHashMap<>();
            List<String> found = new ArrayList<>();
            for (Map.Entry<String, JsonElement> entry : stored.entrySet()) {
                if (!entry.getValue().isJsonObject()) {
                    continue;
                }
                JsonObject kit = entry.getValue().getAsJsonObject();
                String name = kit.has("name") && !kit.get("name").isJsonNull()
                        ? kit.get("name").getAsString() : entry.getKey();
                JsonObject normalized = new JsonObject();
                normalized.addProperty("name", name);
                normalized.add("items", kit.has("items") && kit.get("items").isJsonArray()
                        ? kit.getAsJsonArray("items") : new JsonArray());
                found.add(name);
                index.put(name.toLowerCase(Locale.ROOT), normalized);
            }
            names = List.copyOf(found);
            kits = Map.copyOf(index);
        } catch (Exception exception) {
            KitsBrowser.LOGGER.warn("Could not read {}: {}", FILE, exception.getMessage());
            names = List.of();
            kits = Map.of();
        }
    }
}
