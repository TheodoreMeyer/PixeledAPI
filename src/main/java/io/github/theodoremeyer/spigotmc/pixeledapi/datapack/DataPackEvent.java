package io.github.theodoremeyer.spigotmc.pixeledapi.datapack;

import org.bukkit.entity.Marker;
import org.bukkit.event.Event;

import java.util.Map;

public abstract class DataPackEvent extends Event {

    private final String key;
    private final Map<String, Object> data;
    private final Marker marker;

    protected DataPackEvent(String key, Map<String, Object> data, Marker marker) {
        this.key = key;
        this.data = data;
        this.marker = marker;
    }

    public String getKey() {
        return key;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public Marker getMarker() {
        return marker;
    }
}