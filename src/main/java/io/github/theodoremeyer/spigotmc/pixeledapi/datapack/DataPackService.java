package io.github.theodoremeyer.spigotmc.pixeledapi.datapack;

import org.bukkit.plugin.Plugin;

public class DataPackService {

    private final DataPackEventRegistry registry;
    private final Plugin plugin;

    public DataPackService(Plugin plugin) {
        this.plugin = plugin;
        this.registry = new DataPackEventRegistry();
    }

    public void registerEvent(DataPackEventHandler<?> handler) {
        registry.register(handler);
    }

    public DataPackEventRegistry getRegistry() {
        return registry;
    }

    public void registerListener() {
        plugin.getServer().getPluginManager().registerEvents(
                new MarkerDataListener(registry),
                plugin
        );
    }
}