package io.github.theodoremeyer.spigotmc.pixeledapi.datapack;

import de.tr7zw.changeme.nbtapi.NBTEntity;
import de.tr7zw.changeme.nbtapi.NBTType;
import de.tr7zw.changeme.nbtapi.iface.ReadWriteNBT;
import org.bukkit.entity.Marker;

import java.util.HashMap;
import java.util.Map;

public class NBTReader {

    public static Map<String, Object> readPixelApi(Marker marker) {
        NBTEntity nbt = new NBTEntity(marker);

        if (!nbt.hasTag("PixelAPI")) {
            return Map.of();
        }

        ReadWriteNBT pixelApi = nbt.getCompound("PixelAPI");
        if (pixelApi == null) {
            return Map.of();
        }

        return flatten(pixelApi, "PixelAPI");
    }

    private static Map<String, Object> flatten(ReadWriteNBT compound, String prefix) {
        Map<String, Object> map = new HashMap<>();

        for (String key : compound.getKeys()) {
            String path = prefix + "." + key;

            NBTType type = compound.getType(key);

            Object value = switch (type) {
                case NBTTagString -> compound.getString(key);
                case NBTTagInt -> compound.getInteger(key);
                case NBTTagDouble -> compound.getDouble(key);
                case NBTTagFloat -> compound.getFloat(key);
                case NBTTagLong -> compound.getLong(key);
                case NBTTagByte -> compound.getByte(key); // includes boolean
                case NBTTagShort -> compound.getShort(key);

                case NBTTagCompound -> {
                    ReadWriteNBT nested = compound.getCompound(key);
                    yield flatten(nested, path);
                }

                default -> null;
            };

            if (value instanceof Map<?, ?> nestedMap) {
                map.putAll((Map<String, Object>) nestedMap);
            } else if (value != null) {
                map.put(path, value);
            }
        }

        return map;
    }
}