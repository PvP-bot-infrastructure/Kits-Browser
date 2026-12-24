package ru.stepan1411.kits_browser;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Path;

/** Kits Browser Paper plugin: standalone /kitsbrowser plus kit library sync. */
public final class KitsBrowser extends JavaPlugin {
    public static final String VERSION = "1.0.0";
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("KitsBrowser");
    private static KitsBrowser instance;
    private KitWebConfig config;

    public static KitsBrowser instance() {
        return instance;
    }

    public KitWebConfig config() {
        return config;
    }

    public Path dataDir() {
        return getDataFolder().toPath().toAbsolutePath().normalize();
    }

    @Override
    public void onEnable() {
        instance = this;
        config = KitWebConfig.load(dataDir());
        KitStore.setDataDir(dataDir());
        PluginCommand command = getCommand("kitsbrowser");
        if (command != null) {
            KitCommands executor = new KitCommands(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
        getLogger().info("KitsBrowser ready. Site: " + config.site()
                + ". Account: " + (config.loggedIn() ? config.name() : "not logged in") + ".");
    }
}
