package io.github.theodoremeyer.spigotmc.pixeledapi.datapack;

import java.util.HashMap;
import java.util.Map;

class DataPackEventRegistry {

    private final Map<String, DataPackEventHandler<?>> handlers = new HashMap<>();

    public void register(DataPackEventHandler<?> handler) {
        handlers.put(handler.getKey(), handler);
    }

    public DataPackEventHandler<?> get(String key) {
        return handlers.get(key);
    }
}