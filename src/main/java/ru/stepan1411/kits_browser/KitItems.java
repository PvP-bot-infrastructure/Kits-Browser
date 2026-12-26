package ru.stepan1411.kits_browser;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Converts PvP Bot stack JSON to/from Paper ItemStacks. */
final class KitItems {
    private static final int ARMOR_HEAD = 100;
    private static final int ARMOR_CHEST = 101;
    private static final int ARMOR_LEGS = 102;
    private static final int ARMOR_FEET = 103;
    private static final int OFFHAND = 150;
    private static final Gson GSON = new Gson();
    private static final Method SERIALIZE_JSON;
    private static final Method DESERIALIZE_JSON;

    static {
        Method serialize = null;
        Method deserialize = null;
        try {
            Class<?> unsafe = Bukkit.getUnsafe().getClass();
            serialize = unsafe.getMethod("serializeItemAsJson", ItemStack.class);
            deserialize = unsafe.getMethod("deserializeItemFromJson", JsonObject.class);
        } catch (Exception ignored) {
            serialize = null;
            deserialize = null;
        }
        SERIALIZE_JSON = serialize;
        DESERIALIZE_JSON = deserialize;
    }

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
            JsonObject json = serializeStack(stack);
            if (json == null) {
                return;
            }
            JsonObject entry = new JsonObject();
            entry.addProperty("slot", slot);
            entry.add("stack", json);
            items.add(entry);
        } catch (Exception exception) {
            KitsBrowser.instance().getLogger().warning("Could not encode kit item: " + exception.getMessage());
        }
    }

    private static JsonObject serializeStack(ItemStack stack) throws Exception {
        if (SERIALIZE_JSON != null) {
            JsonObject json = (JsonObject) SERIALIZE_JSON.invoke(Bukkit.getUnsafe(), stack);
            json.remove("DataVersion");
            return narrowEnchantments(json);
        }
        byte[] bytes = stack.serializeAsBytes();
        Map<String, Object> root = NbtBin.read(bytes);
        if (root.containsKey("components") || root.containsKey("count")) {
            JsonElement json = toJson(root);
            if (json.isJsonObject()) {
                JsonObject copy = json.getAsJsonObject();
                copy.remove("DataVersion");
                return narrowEnchantments(copy);
            }
        }
        return oldToJson(root);
    }

    /** Decodes an ItemStack NBT byte array (PvpBot b64: item) into a PvP Bot stack JSON. */
    static JsonObject stackFromBytes(byte[] bytes) {
        try {
            Map<String, Object> root = NbtBin.read(bytes);
            if (root.containsKey("components") || root.containsKey("count")) {
                JsonElement json = toJson(root);
                if (json.isJsonObject()) {
                    JsonObject stack = json.getAsJsonObject();
                    stack.remove("DataVersion");
                    return narrowEnchantments(stack);
                }
                return null;
            }
            return oldToJson(root);
        } catch (Exception exception) {
            return null;
        }
    }

    static ItemStack toItem(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            return null;
        }
        try {
            JsonObject stack = element.getAsJsonObject().deepCopy();
            ItemStack item;
            if (DESERIALIZE_JSON != null) {
                item = invokeModern(stack, true);
                if (item == null || item.getType().isAir()) {
                    item = invokeModern(stack, false);
                }
            } else {
                item = null;
                if (stack.has("components")) {
                    JsonObject wide = stack.deepCopy();
                    widenEnchantments(wide);
                    Map<String, Object> nbt = toNbt(wide);
                    nbt.put("DataVersion", Bukkit.getUnsafe().getDataVersion());
                    try {
                        item = ItemStack.deserializeBytes(NbtBin.write(nbt));
                    } catch (Exception ignored) {
                        item = null;
                    }
                    if (item != null && item.getType().isAir()) {
                        item = null;
                    }
                }
                if (item == null) {
                    Map<String, Object> nbt = oldFromJson(stack);
                    nbt.put("DataVersion", Bukkit.getUnsafe().getDataVersion());
                    item = ItemStack.deserializeBytes(NbtBin.write(nbt));
                }
            }
            return item == null || item.getType().isAir() ? null : item;
        } catch (Exception exception) {
            Throwable cause = exception.getCause() != null ? exception.getCause() : exception;
            KitsBrowser.instance().getLogger().warning("Could not decode kit item: " + cause);
            return null;
        }
    }

    private static ItemStack invokeModern(JsonObject stack, boolean nestedEnchantments) {
        try {
            JsonObject wire = stack.deepCopy();
            if (nestedEnchantments) {
                widenEnchantments(wire);
            } else {
                normalizeTextComponents(wire);
            }
            wire.addProperty("DataVersion", Bukkit.getUnsafe().getDataVersion());
            return (ItemStack) DESERIALIZE_JSON.invoke(Bukkit.getUnsafe(), wire);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static void normalizeTextComponents(JsonObject stack) {
        JsonObject components = stack.has("components") && stack.get("components").isJsonObject()
                ? stack.getAsJsonObject("components") : null;
        if (components == null) {
            return;
        }
        if (components.has("minecraft:custom_name")) {
            components.addProperty("minecraft:custom_name", textString(components.get("minecraft:custom_name")));
        }
        if (components.has("minecraft:lore") && components.get("minecraft:lore").isJsonArray()) {
            JsonArray lore = new JsonArray();
            for (JsonElement line : components.getAsJsonArray("minecraft:lore")) {
                lore.add(textString(line));
            }
            components.add("minecraft:lore", lore);
        }
    }

    private static void widenEnchantments(JsonObject stack) {
        JsonObject components = stack.has("components") && stack.get("components").isJsonObject()
                ? stack.getAsJsonObject("components") : null;
        if (components == null) {
            return;
        }
        for (String key : new String[]{"minecraft:enchantments", "minecraft:stored_enchantments"}) {
            if (components.has(key) && components.get(key).isJsonObject()) {
                JsonObject enchants = components.getAsJsonObject(key);
                if (!enchants.has("levels")) {
                    JsonObject wrapper = new JsonObject();
                    wrapper.add("levels", enchants.deepCopy());
                    components.add(key, wrapper);
                }
            }
        }
        normalizeTextComponents(stack);
    }

    private static String textString(JsonElement value) {
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            String raw = value.getAsString();
            try {
                JsonElement parsed = JsonParser.parseString(raw);
                if (parsed.isJsonObject() || parsed.isJsonArray()) {
                    return GSON.toJson(parsed);
                }
            } catch (Exception ignored) {
                // Plain text, not a serialized component.
            }
            JsonObject component = new JsonObject();
            component.addProperty("text", raw);
            return GSON.toJson(component);
        }
        if (value.isJsonPrimitive()) {
            JsonObject component = new JsonObject();
            component.addProperty("text", value.getAsString());
            return GSON.toJson(component);
        }
        return GSON.toJson(value);
    }

    private static JsonObject narrowEnchantments(JsonObject stack) {
        JsonObject components = stack.has("components") && stack.get("components").isJsonObject()
                ? stack.getAsJsonObject("components") : null;
        if (components == null) {
            return stack;
        }
        for (String key : new String[]{"minecraft:enchantments", "minecraft:stored_enchantments"}) {
            if (components.has(key) && components.get(key).isJsonObject()) {
                JsonObject enchants = components.getAsJsonObject(key);
                if (enchants.has("levels") && enchants.get("levels").isJsonObject()) {
                    components.add(key, enchants.getAsJsonObject("levels").deepCopy());
                }
            }
        }
        if (components.has("minecraft:custom_name")) {
            String plain = plainText(components.get("minecraft:custom_name"));
            if (plain != null) {
                components.addProperty("minecraft:custom_name", plain);
            }
        }
        if (components.has("minecraft:lore") && components.get("minecraft:lore").isJsonArray()) {
            JsonArray lore = new JsonArray();
            for (JsonElement line : components.getAsJsonArray("minecraft:lore")) {
                String plain = plainText(line);
                if (plain != null) {
                    lore.add(plain);
                } else {
                    lore.add(line);
                }
            }
            components.add("minecraft:lore", lore);
        }
        return stack;
    }

    private static String plainText(JsonElement value) {
        try {
            JsonElement parsed = value;
            if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                try {
                    parsed = JsonParser.parseString(value.getAsString());
                } catch (Exception ignored) {
                    return value.getAsString();
                }
            }
            StringBuilder out = new StringBuilder();
            if (flattenText(parsed, out)) {
                return out.toString();
            }
        } catch (Exception ignored) {
            // Keep the original value if it is not a simple text component.
        }
        return null;
    }

    private static boolean flattenText(JsonElement element, StringBuilder out) {
        if (element.isJsonPrimitive()) {
            out.append(element.getAsString());
            return true;
        }
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                flattenText(child, out);
            }
            return true;
        }
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("text")) {
                out.append(object.get("text").getAsString());
            }
            if (object.has("extra") && object.get("extra").isJsonArray()) {
                for (JsonElement child : object.getAsJsonArray("extra")) {
                    flattenText(child, out);
                }
            }
            return true;
        }
        return false;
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

    // ---- Legacy 1.20.x item NBT (pre-1.20.5 Count/tag format) ----

    private static JsonElement toJson(Object value) {
        if (value instanceof Map<?, ?> map) {
            JsonObject object = new JsonObject();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                object.add(String.valueOf(entry.getKey()), toJson(entry.getValue()));
            }
            return object;
        }
        if (value instanceof List<?> list) {
            JsonArray array = new JsonArray();
            for (Object item : list) {
                array.add(toJson(item));
            }
            return array;
        }
        if (value instanceof byte[] bytes) {
            return new JsonPrimitive(java.util.Base64.getEncoder().encodeToString(bytes));
        }
        if (value instanceof int[] array) {
            JsonArray out = new JsonArray();
            for (int item : array) {
                out.add(item);
            }
            return out;
        }
        if (value instanceof long[] array) {
            JsonArray out = new JsonArray();
            for (long item : array) {
                out.add(item);
            }
            return out;
        }
        if (value instanceof Number number) {
            return new JsonPrimitive(number);
        }
        if (value instanceof Boolean bool) {
            return new JsonPrimitive(bool);
        }
        return new JsonPrimitive(String.valueOf(value));
    }

    private static Map<String, Object> toNbt(JsonElement element) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (element == null || !element.isJsonObject()) {
            return map;
        }
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            JsonElement value = entry.getValue();
            if (value.isJsonObject()) {
                map.put(entry.getKey(), toNbt(value));
            } else if (value.isJsonArray()) {
                List<Object> list = new ArrayList<>();
                for (JsonElement item : value.getAsJsonArray()) {
                    if (item.isJsonObject()) {
                        list.add(toNbt(item));
                    } else if (item.isJsonPrimitive() && item.getAsJsonPrimitive().isNumber()) {
                        list.add(item.getAsNumber().intValue());
                    } else {
                        list.add(item.getAsString());
                    }
                }
                map.put(entry.getKey(), list);
            } else if (value.isJsonPrimitive()) {
                JsonPrimitive primitive = value.getAsJsonPrimitive();
                if (primitive.isBoolean()) {
                    map.put(entry.getKey(), (byte) (primitive.getAsBoolean() ? 1 : 0));
                } else if (primitive.isNumber()) {
                    double d = primitive.getAsDouble();
                    if (d == Math.rint(d) && d >= Integer.MIN_VALUE && d <= Integer.MAX_VALUE) {
                        map.put(entry.getKey(), primitive.getAsInt());
                    } else {
                        map.put(entry.getKey(), d);
                    }
                } else {
                    map.put(entry.getKey(), primitive.getAsString());
                }
            }
        }
        return map;
    }

    private static JsonObject oldToJson(Map<String, Object> root) {
        JsonObject stack = new JsonObject();
        if (root.get("id") instanceof String id) {
            stack.addProperty("id", id);
        }
        if (root.get("Count") instanceof Number count) {
            stack.addProperty("count", count.intValue());
        }
        Map<String, Object> tag = asMap(root.get("tag"));
        Map<String, Object> components = new LinkedHashMap<>();
        if (tag != null) {
            if (tag.get("Enchantments") instanceof List<?> list) {
                components.put("minecraft:enchantments", enchantmentsToJson(list));
            }
            if (tag.get("StoredEnchantments") instanceof List<?> list) {
                components.put("minecraft:stored_enchantments", enchantmentsToJson(list));
            }
            if (tag.get("Unbreakable") instanceof Number number && number.intValue() != 0) {
                components.put("minecraft:unbreakable", new JsonObject());
            }
            if (tag.get("Damage") instanceof Number number) {
                components.put("minecraft:damage", new JsonPrimitive(number.intValue()));
            }
            if (tag.get("Potion") instanceof String potion) {
                JsonObject contents = new JsonObject();
                contents.addProperty("potion", potion);
                components.put("minecraft:potion_contents", contents);
            }
            if (tag.get("display") instanceof Map<?, ?> display) {
                if (display.get("Name") instanceof String name) {
                    components.put("minecraft:custom_name", parseText(name));
                }
                if (display.get("Lore") instanceof List<?> lore) {
                    JsonArray array = new JsonArray();
                    for (Object line : lore) {
                        if (line instanceof String text) {
                            array.add(parseText(text));
                        }
                    }
                    components.put("minecraft:lore", array);
                }
                if (display.get("color") instanceof Number color) {
                    JsonObject dyed = new JsonObject();
                    dyed.addProperty("rgb", color.intValue());
                    components.put("minecraft:dyed_color", dyed);
                }
            }
        }
        if (!components.isEmpty()) {
            JsonObject all = new JsonObject();
            for (Map.Entry<String, Object> entry : components.entrySet()) {
                all.add(entry.getKey(), (JsonElement) entry.getValue());
            }
            stack.add("components", all);
        }
        return stack;
    }

    private static JsonElement parseText(String value) {
        try {
            return JsonParser.parseString(value);
        } catch (Exception exception) {
            return new JsonPrimitive(value);
        }
    }

    private static JsonElement enchantmentsToJson(List<?> list) {
        JsonObject result = new JsonObject();
        for (Object entry : list) {
            if (entry instanceof Map<?, ?> map && map.get("id") instanceof String id) {
                int level = map.get("lvl") instanceof Number number ? number.intValue() : 1;
                result.addProperty(id, level);
            }
        }
        return result;
    }

    private static Map<String, Object> oldFromJson(JsonObject stack) {
        Map<String, Object> root = new LinkedHashMap<>();
        if (stack.get("id") instanceof JsonPrimitive id && id.isString()) {
            root.put("id", id.getAsString());
        }
        int count = stack.has("count") ? stack.get("count").getAsInt() : 1;
        root.put("Count", (byte) count);
        Map<String, Object> tag = new LinkedHashMap<>();
        JsonObject components = stack.has("components") && stack.get("components").isJsonObject()
                ? stack.getAsJsonObject("components") : null;
        Map<String, Object> display = new LinkedHashMap<>();
        if (components != null) {
            if (components.has("minecraft:enchantments") && components.get("minecraft:enchantments").isJsonObject()) {
                tag.put("Enchantments", enchantmentsFromJson(components.getAsJsonObject("minecraft:enchantments")));
            }
            if (components.has("minecraft:stored_enchantments")
                    && components.get("minecraft:stored_enchantments").isJsonObject()) {
                tag.put("StoredEnchantments", enchantmentsFromJson(
                        components.getAsJsonObject("minecraft:stored_enchantments")));
            }
            if (components.has("minecraft:unbreakable")) {
                tag.put("Unbreakable", (byte) 1);
            }
            if (components.has("minecraft:damage") && components.get("minecraft:damage").isJsonPrimitive()) {
                tag.put("Damage", components.get("minecraft:damage").getAsInt());
            }
            if (components.has("minecraft:potion_contents")
                    && components.get("minecraft:potion_contents").isJsonObject()) {
                JsonObject contents = components.getAsJsonObject("minecraft:potion_contents");
                if (contents.has("potion")) {
                    tag.put("Potion", contents.get("potion").getAsString());
                }
            }
            if (components.has("minecraft:custom_name")) {
                display.put("Name", GSON.toJson(textJson(components.get("minecraft:custom_name"))));
            }
            if (components.has("minecraft:lore") && components.get("minecraft:lore").isJsonArray()) {
                List<Object> lore = new ArrayList<>();
                for (JsonElement line : components.getAsJsonArray("minecraft:lore")) {
                    lore.add(GSON.toJson(textJson(line)));
                }
                display.put("Lore", lore);
            }
            if (components.has("minecraft:dyed_color")) {
                JsonElement dyed = components.get("minecraft:dyed_color");
                if (dyed.isJsonPrimitive()) {
                    display.put("color", dyed.getAsInt());
                } else if (dyed.isJsonObject() && dyed.getAsJsonObject().has("rgb")) {
                    display.put("color", dyed.getAsJsonObject().get("rgb").getAsInt());
                }
            }
        }
        if (!display.isEmpty()) {
            tag.put("display", display);
        }
        if (!tag.isEmpty()) {
            root.put("tag", tag);
        }
        return root;
    }

    private static JsonElement textJson(JsonElement value) {
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            JsonObject text = new JsonObject();
            text.addProperty("text", value.getAsString());
            return text;
        }
        return value;
    }

    private static List<Object> enchantmentsFromJson(JsonObject object) {
        List<Object> list = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            if (!entry.getValue().isJsonPrimitive()) {
                continue;
            }
            Map<String, Object> enchant = new LinkedHashMap<>();
            enchant.put("id", entry.getKey());
            enchant.put("lvl", (short) entry.getValue().getAsInt());
            list.add(enchant);
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value) {
        return value instanceof Map<?, ?> ? (Map<String, Object>) value : null;
    }
}
