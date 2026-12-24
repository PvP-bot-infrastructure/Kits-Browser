package ru.stepan1411.kits_browser;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Applies a kit JSON from the site to a player's inventory. Slot codes match
 * PvP Bot's Kit: 0..35 inventory, 100..103 armour, 150 offhand.
 */
final class KitSnapshot {
    private static final int ARMOR_HEAD = 100;
    private static final int ARMOR_CHEST = 101;
    private static final int ARMOR_LEGS = 102;
    private static final int ARMOR_FEET = 103;
    private static final int OFFHAND_SLOT = 150;

    private KitSnapshot() {
    }

    /** Snapshots the player's inventory into a PvP Bot format kit. */
    static JsonObject createFromInventory(String name, ServerPlayer player) {
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE,
                player.level().getServer().registryAccess());
        JsonArray items = new JsonArray();
        for (int slot = 0; slot < 36; slot++) {
            addEncoded(items, ops, player.getInventory().getItem(slot), slot);
        }
        addEncoded(items, ops, player.getItemBySlot(EquipmentSlot.HEAD), ARMOR_HEAD);
        addEncoded(items, ops, player.getItemBySlot(EquipmentSlot.CHEST), ARMOR_CHEST);
        addEncoded(items, ops, player.getItemBySlot(EquipmentSlot.LEGS), ARMOR_LEGS);
        addEncoded(items, ops, player.getItemBySlot(EquipmentSlot.FEET), ARMOR_FEET);
        addEncoded(items, ops, player.getItemBySlot(EquipmentSlot.OFFHAND), OFFHAND_SLOT);
        JsonObject kit = new JsonObject();
        kit.addProperty("name", name);
        kit.add("items", items);
        return kit;
    }

    private static void addEncoded(JsonArray items, RegistryOps<JsonElement> ops, ItemStack stack, int slot) {
        if (stack.isEmpty()) {
            return;
        }
        JsonElement encoded = ItemStack.CODEC.encodeStart(ops, stack).result().orElse(null);
        if (encoded == null) {
            return;
        }
        JsonObject entry = new JsonObject();
        entry.addProperty("slot", slot);
        entry.add("stack", encoded);
        items.add(entry);
    }

    /** Replaces the player's inventory with the kit. Returns how many items landed. */
    static int apply(JsonObject kit, ServerPlayer player) {
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE,
                player.level().getServer().registryAccess());
        player.getInventory().clearContent();
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND}) {
            player.setItemSlot(slot, ItemStack.EMPTY);
        }

        int applied = 0;
        JsonArray items = kit.has("items") && kit.get("items").isJsonArray()
                ? kit.getAsJsonArray("items") : new JsonArray();
        for (JsonElement element : items) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject entry = element.getAsJsonObject();
            if (!entry.has("slot") || !entry.has("stack")) {
                continue;
            }
            ItemStack stack = ItemStack.CODEC.parse(ops, entry.get("stack"))
                    .result().orElse(ItemStack.EMPTY);
            if (stack.isEmpty()) {
                KitsBrowser.LOGGER.warn("Skipping an unreadable item in kit '{}'",
                        kit.has("name") ? kit.get("name").getAsString() : "?");
                continue;
            }
            int slot = entry.get("slot").getAsInt();
            if (slot >= 0 && slot < 36) {
                player.getInventory().setItem(slot, stack);
            } else {
                EquipmentSlot equipment = switch (slot) {
                    case ARMOR_HEAD -> EquipmentSlot.HEAD;
                    case ARMOR_CHEST -> EquipmentSlot.CHEST;
                    case ARMOR_LEGS -> EquipmentSlot.LEGS;
                    case ARMOR_FEET -> EquipmentSlot.FEET;
                    case OFFHAND_SLOT -> EquipmentSlot.OFFHAND;
                    default -> null;
                };
                if (equipment == null) {
                    continue;
                }
                player.setItemSlot(equipment, stack);
            }
            applied++;
        }
        player.getInventory().setSelectedSlot(0);
        player.setItemInHand(InteractionHand.MAIN_HAND, player.getInventory().getItem(0));
        return applied;
    }
}
