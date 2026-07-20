package io.github.theodoremeyer.spigotmc.pixeledapi.datapack;

import org.bukkit.Bukkit;
import org.bukkit.entity.Marker;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;

import java.util.Map;

public class MarkerDataListener implements Listener {

    private final DataPackEventRegistry registry;

    public MarkerDataListener(DataPackEventRegistry registry) {
        this.registry = registry;
    }

    @EventHandler
    public void onSpawn(EntitySpawnEvent event) {
        if (!(event.getEntity() instanceof Marker marker)) return;

        // Only read PixelAPI data (fast + minimal)
        Map<String, Object> data = NBTReader.readPixelApi(marker);

        if (data.isEmpty()) return;

        Object keyObj = data.get("PixelAPI.key");
        if (!(keyObj instanceof String key)) return;

        DataPackEventHandler<?> handler = registry.get(key);
        if (handler == null) return;

        DataPackEvent dpEvent = handler.create(data, marker);

        Bukkit.getPluginManager().callEvent(dpEvent);

        // Optional: remove marker after processing
        // marker.remove();
    }
}