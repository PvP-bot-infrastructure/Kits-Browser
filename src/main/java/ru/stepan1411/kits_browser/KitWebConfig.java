package ru.stepan1411.kits_browser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The mod's own settings: which site it talks to and the account token from
 * /pvpbot kit login.
 */
final class KitWebConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    static final String DEFAULT_SITE = "https://stepan1411.site";

    private final Path path;
    private String site = DEFAULT_SITE;
    private String name = "";
    private String token = "";

    private KitWebConfig(Path path) {
        this.path = path;
    }

    static KitWebConfig load() {
        KitWebConfig config = new KitWebConfig(
                FabricLoader.getInstance().getConfigDir().resolve("kitsbrowser.json"));
        if (!Files.isRegularFile(config.path)) {
            return config;
        }
        try {
            JsonObject root = JsonParser.parseString(
                    Files.readString(config.path, StandardCharsets.UTF_8)).getAsJsonObject();
            if (root.has("site")) {
                String value = root.get("site").getAsString().trim();
                // Old dev configs pointed at localhost; keep them working against the public backend.
                if (!value.isEmpty() && !isLocalSite(value)) {
                    config.site = value;
                }
            }
            if (root.has("name")) {
                config.name = root.get("name").getAsString();
            }
            if (root.has("token")) {
                config.token = root.get("token").getAsString();
            }
        } catch (Exception exception) {
            KitsBrowser.LOGGER.warn("Could not read {}: {}", config.path, exception.getMessage());
        }
        return config;
    }

    private static boolean isLocalSite(String value) {
        try {
            String host = java.net.URI.create(value).getHost();
            return host == null || host.equalsIgnoreCase("localhost")
                    || host.equals("127.0.0.1") || host.equals("::1") || host.equals("[::1]");
        } catch (IllegalArgumentException exception) {
            return true;
        }
    }

    String site() {
        return site;
    }

    String name() {
        return name;
    }

    String token() {
        return token;
    }

    boolean loggedIn() {
        return !token.isEmpty();
    }

    void session(String name, String token) {
        this.name = name;
        this.token = token;
        save();
    }

    void clear() {
        this.name = "";
        this.token = "";
        save();
    }

    private void save() {
        JsonObject root = new JsonObject();
        root.addProperty("site", site);
        root.addProperty("name", name);
        root.addProperty("token", token);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            KitsBrowser.LOGGER.error("Could not save {}", path, exception);
        }
    }
}
