package ru.stepan1411.kits_browser;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/** Minimal SNBT parser for PvP Bot Fabric kit items (NBT string -> JSON). */
final class Snbt {
    private final String text;
    private int index;

    private Snbt(String text) {
        this.text = text == null ? "" : text;
    }

    static JsonElement parse(String text) {
        Snbt parser = new Snbt(text);
        parser.skip();
        return parser.value();
    }

    private JsonElement value() {
        skip();
        if (index >= text.length()) {
            throw new IllegalArgumentException("Unexpected end of SNBT");
        }
        char c = text.charAt(index);
        if (c == '{') {
            return compound();
        }
        if (c == '[') {
            return list();
        }
        if (c == '"' || c == '\'') {
            return new JsonPrimitive(quoted(c));
        }
        return unquoted();
    }

    private JsonObject compound() {
        JsonObject object = new JsonObject();
        index++;
        skip();
        if (peek() == '}') {
            index++;
            return object;
        }
        while (true) {
            skip();
            String key = peek() == '"' || peek() == '\'' ? quoted(text.charAt(index)) : token(":");
            skip();
            if (peek() != ':') {
                throw new IllegalArgumentException("Expected ':' in SNBT");
            }
            index++;
            object.add(key, value());
            skip();
            char c = peek();
            if (c == ',') {
                index++;
            } else if (c == '}') {
                index++;
                return object;
            } else {
                throw new IllegalArgumentException("Expected ',' or '}' in SNBT");
            }
        }
    }

    private JsonArray list() {
        JsonArray array = new JsonArray();
        index++;
        skip();
        if (peek() == ']') {
            index++;
            return array;
        }
        // Typed arrays: [I;1,2,3], [B;...], [L;...]
        if (index + 1 < text.length() && text.charAt(index + 1) == ';'
                && "BILbil".indexOf(text.charAt(index)) >= 0) {
            index += 2;
        }
        skip();
        if (peek() == ']') {
            index++;
            return array;
        }
        while (true) {
            array.add(value());
            skip();
            char c = peek();
            if (c == ',') {
                index++;
            } else if (c == ']') {
                index++;
                return array;
            } else {
                throw new IllegalArgumentException("Expected ',' or ']' in SNBT");
            }
        }
    }

    private JsonElement unquoted() {
        String token = token(",}] \t\r\n");
        if ("true".equalsIgnoreCase(token)) {
            return new JsonPrimitive(Boolean.TRUE);
        }
        if ("false".equalsIgnoreCase(token)) {
            return new JsonPrimitive(Boolean.FALSE);
        }
        if (token.length() > 1) {
            char suffix = Character.toLowerCase(token.charAt(token.length() - 1));
            String body = token.substring(0, token.length() - 1);
            if ("bslfd".indexOf(suffix) >= 0) {
                try {
                    if (suffix == 'f' || suffix == 'd') {
                        return new JsonPrimitive(Double.parseDouble(body));
                    }
                    return new JsonPrimitive(Long.parseLong(body));
                } catch (NumberFormatException ignored) {
                    // Likely a normal unquoted string ending with one of those letters.
                }
            }
        }
        try {
            return new JsonPrimitive(Long.parseLong(token));
        } catch (NumberFormatException ignored) {
            // Plain string.
        }
        return new JsonPrimitive(token);
    }

    private String quoted(char quote) {
        index++;
        StringBuilder out = new StringBuilder();
        while (index < text.length()) {
            char c = text.charAt(index++);
            if (c == quote) {
                return out.toString();
            }
            if (c != '\\') {
                out.append(c);
                continue;
            }
            if (index >= text.length()) {
                break;
            }
            char escape = text.charAt(index++);
            switch (escape) {
                case 'n' -> out.append('\n');
                case 't' -> out.append('\t');
                case 'r' -> out.append('\r');
                case 'b' -> out.append('\b');
                case 'f' -> out.append('\f');
                case 'u' -> {
                    if (index + 4 <= text.length()) {
                        out.append((char) Integer.parseInt(text.substring(index, index + 4), 16));
                        index += 4;
                    }
                }
                default -> out.append(escape);
            }
        }
        throw new IllegalArgumentException("Unterminated SNBT string");
    }

    private String token(String stops) {
        int start = index;
        while (index < text.length() && stops.indexOf(text.charAt(index)) < 0) {
            index++;
        }
        return text.substring(start, index);
    }

    private char peek() {
        return index < text.length() ? text.charAt(index) : '\0';
    }

    private void skip() {
        while (index < text.length() && Character.isWhitespace(text.charAt(index))) {
            index++;
        }
    }
}
