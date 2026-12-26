package ru.stepan1411.kits_browser;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** Minimal binary NBT reader/writer used for Paper 1.20.x ItemStack bytes. */
final class NbtBin {
    private NbtBin() {
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> read(byte[] data) throws IOException {
        ByteArrayInputStream raw = new ByteArrayInputStream(data);
        java.io.InputStream in = raw;
        if (data.length > 2 && (data[0] & 0xFF) == 0x1f && (data[1] & 0xFF) == 0x8b) {
            in = new GZIPInputStream(raw);
        }
        DataInputStream dis = new DataInputStream(in);
        int type = dis.readUnsignedByte();
        if (type != 10) {
            throw new IOException("NBT root is not a compound");
        }
        dis.readUTF();
        return (Map<String, Object>) readPayload(dis, type);
    }

    static byte[] write(Map<String, Object> root) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(bytes);
             DataOutputStream dos = new DataOutputStream(gzip)) {
            dos.writeByte(10);
            dos.writeUTF("");
            writePayload(dos, root);
            dos.writeByte(0);
        }
        return bytes.toByteArray();
    }

    private static Object readPayload(DataInputStream dis, int type) throws IOException {
        return switch (type) {
            case 1 -> dis.readByte();
            case 2 -> dis.readShort();
            case 3 -> dis.readInt();
            case 4 -> dis.readLong();
            case 5 -> dis.readFloat();
            case 6 -> dis.readDouble();
            case 7 -> {
                byte[] value = new byte[dis.readInt()];
                dis.readFully(value);
                yield value;
            }
            case 8 -> dis.readUTF();
            case 9 -> {
                int elementType = dis.readUnsignedByte();
                int length = dis.readInt();
                List<Object> list = new ArrayList<>(length);
                for (int i = 0; i < length; i++) {
                    list.add(readPayload(dis, elementType));
                }
                yield list;
            }
            case 10 -> {
                Map<String, Object> map = new LinkedHashMap<>();
                while (true) {
                    int childType = dis.readUnsignedByte();
                    if (childType == 0) {
                        break;
                    }
                    String name = dis.readUTF();
                    map.put(name, readPayload(dis, childType));
                }
                yield map;
            }
            case 11 -> {
                int[] value = new int[dis.readInt()];
                for (int i = 0; i < value.length; i++) {
                    value[i] = dis.readInt();
                }
                yield value;
            }
            case 12 -> {
                long[] value = new long[dis.readInt()];
                for (int i = 0; i < value.length; i++) {
                    value[i] = dis.readLong();
                }
                yield value;
            }
            default -> throw new IOException("Unknown NBT tag " + type);
        };
    }

    private static void writePayload(DataOutputStream dos, Object value) throws IOException {
        if (value instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                int type = typeOf(entry.getValue());
                if (type < 0) {
                    continue;
                }
                dos.writeByte(type);
                dos.writeUTF(String.valueOf(entry.getKey()));
                writePayload(dos, entry.getValue());
            }
            dos.writeByte(0);
        } else if (value instanceof List<?> list) {
            int elementType = 0;
            for (Object item : list) {
                elementType = typeOf(item);
                if (elementType >= 0) {
                    break;
                }
            }
            if (elementType < 0) {
                elementType = 0;
            }
            dos.writeByte(elementType);
            dos.writeInt(list.size());
            for (Object item : list) {
                writePayload(dos, item);
            }
        } else if (value instanceof Boolean bool) {
            dos.writeByte(bool ? 1 : 0);
        } else if (value instanceof Byte number) {
            dos.writeByte(number);
        } else if (value instanceof Short number) {
            dos.writeShort(number);
        } else if (value instanceof Integer number) {
            dos.writeInt(number);
        } else if (value instanceof Long number) {
            dos.writeLong(number);
        } else if (value instanceof Float number) {
            dos.writeFloat(number);
        } else if (value instanceof Double number) {
            dos.writeDouble(number);
        } else if (value instanceof byte[] array) {
            dos.writeInt(array.length);
            dos.write(array);
        } else if (value instanceof String text) {
            dos.writeUTF(text);
        } else if (value instanceof int[] array) {
            dos.writeInt(array.length);
            for (int item : array) {
                dos.writeInt(item);
            }
        } else if (value instanceof long[] array) {
            dos.writeInt(array.length);
            for (long item : array) {
                dos.writeLong(item);
            }
        } else if (value == null) {
            // Should not appear in NBT; treated as an empty compound by callers.
        } else {
            dos.writeUTF(String.valueOf(value));
        }
    }

    private static int typeOf(Object value) {
        if (value instanceof Byte || value instanceof Boolean) {
            return 1;
        }
        if (value instanceof Short) {
            return 2;
        }
        if (value instanceof Integer) {
            return 3;
        }
        if (value instanceof Long) {
            return 4;
        }
        if (value instanceof Float) {
            return 5;
        }
        if (value instanceof Double) {
            return 6;
        }
        if (value instanceof byte[]) {
            return 7;
        }
        if (value instanceof String) {
            return 8;
        }
        if (value instanceof List<?>) {
            return 9;
        }
        if (value instanceof Map<?, ?>) {
            return 10;
        }
        if (value instanceof int[]) {
            return 11;
        }
        if (value instanceof long[]) {
            return 12;
        }
        return -1;
    }
}
