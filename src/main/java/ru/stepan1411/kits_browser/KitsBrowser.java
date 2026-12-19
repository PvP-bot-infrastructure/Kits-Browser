package ru.stepan1411.kits_browser;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Kits Browser: adds login/logout/upload/download/website under PvP Bot's
 * /pvpbot kit command and talks to the stepan1411 site's kit library.
 */
public class KitsBrowser implements ModInitializer {
	public static final String MOD_ID = "kits_browser";
	public static final String VERSION = "1.0.0";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	static KitWebConfig CONFIG;

	@Override
	public void onInitialize() {
		CONFIG = KitWebConfig.load();
		// Two hooks, both idempotent: PvP Bot's own CommandRegistrationCallback
		// listener can register after this mod's, so the "kit" node may not exist
		// yet during that event. SERVER_STARTING runs after the whole tree is
		// built and before any player can join.
		CommandRegistrationCallback.EVENT.register((dispatcher, registry, selection) ->
				KitWebCommands.install(dispatcher, CONFIG));
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			if (!KitWebCommands.install(server.getCommands().getDispatcher(), CONFIG)) {
				LOGGER.warn("PvP Bot's /pvpbot kit command is missing; "
						+ "Kits Browser commands are unavailable.");
			}
		});
		LOGGER.info("Kits Browser ready. Site: {}. Account: {}.",
				CONFIG.site(), CONFIG.loggedIn() ? CONFIG.name() : "not logged in");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
