package io.github.theodoremeyer.spigotmc.pixeledapi.datapack;

import org.bukkit.entity.Marker;

import java.util.Map;

public interface DataPackEventHandler<T extends DataPackEvent> {

    String getKey();

    T create(Map<String, Object> data, Marker marker);
}