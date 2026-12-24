package ru.stepan1411.kits_browser;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/** Converts PvP Bot stack JSON to/from Paper ItemStacks via the server's unsafe JSON codec. */
final class KitItems {
    private static final int ARMOR_HEAD = 100;
    private static final int ARMOR_CHEST = 101;
    private static final int ARMOR_LEGS = 102;
    private static final int ARMOR_FEET = 103;
    private static final int OFFHAND = 150;

    private KitItems() {
    }

    static JsonObject createFromInventory(String name, Player player) {
        JsonArray items = new JsonArray();
        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < 36; slot++) {
            add(items, inventory.getItem(slot), slot);
        }
        add(items, inventory.getItem(36), ARMOR_FEET);
        add(items, inventory.getItem(37), ARMOR_LEGS);
        add(items, inventory.getItem(38), ARMOR_CHEST);
        add(items, inventory.getItem(39), ARMOR_HEAD);
        add(items, inventory.getItem(40), OFFHAND);
        JsonObject kit = new JsonObject();
        kit.addProperty("name", name);
        kit.add("items", items);
        return kit;
    }

    private static void add(JsonArray items, ItemStack stack, int slot) {
        if (stack == null || stack.getType().isAir()) {
            return;
        }
        try {
            JsonObject json = Bukkit.getUnsafe().serializeItemAsJson(stack);
            json.remove("DataVersion");
            JsonObject entry = new JsonObject();
            entry.addProperty("slot", slot);
            entry.add("stack", json);
            items.add(entry);
        } catch (Exception exception) {
            KitsBrowser.instance().getLogger().warning("Could not encode kit item: " + exception.getMessage());
        }
    }

    static ItemStack toItem(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            return null;
        }
        JsonObject stack = element.getAsJsonObject().deepCopy();
        stack.addProperty("DataVersion", Bukkit.getUnsafe().getDataVersion());
        try {
            ItemStack item = Bukkit.getUnsafe().deserializeItemFromJson(stack);
            return item.getType().isAir() ? null : item;
        } catch (Exception exception) {
            return null;
        }
    }

    static int apply(JsonObject kit, Player player) {
        JsonArray items = kit.has("items") && kit.get("items").isJsonArray()
                ? kit.getAsJsonArray("items") : new JsonArray();
        PlayerInventory inventory = player.getInventory();
        inventory.clear();
        int applied = 0;
        for (JsonElement element : items) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject entry = element.getAsJsonObject();
            if (!entry.has("slot") || !entry.has("stack")) {
                continue;
            }
            ItemStack item = toItem(entry.get("stack"));
            if (item == null) {
                continue;
            }
            int slot = entry.get("slot").getAsInt();
            Integer target = switch (slot) {
                case ARMOR_HEAD -> 39;
                case ARMOR_CHEST -> 38;
                case ARMOR_LEGS -> 37;
                case ARMOR_FEET -> 36;
                case OFFHAND -> 40;
                default -> slot >= 0 && slot < 36 ? slot : null;
            };
            if (target == null) {
                continue;
            }
            inventory.setItem(target, item);
            applied++;
        }
        inventory.setHeldItemSlot(0);
        player.updateInventory();
        return applied;
    }
}
