package io.github.theodoremeyer.spigotmc.pixeledapi.data.player;

import io.github.theodoremeyer.spigotmc.pixeledapi.data.IDataStore;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Stores per-player PlayerData objects
 */
public class PlayerDataStore implements IDataStore, Listener {

    private final Map<UUID, PlayerData> playerDataMap = new HashMap<>();

    @Override
    public void load() {
        OfflinePlayer[] offlinePlayers = Bukkit.getOfflinePlayers();
        for (OfflinePlayer offline : offlinePlayers) {
            if (offline == null || offline.getName() == null ) continue;
            getOrCreate(offline.getUniqueId(), offline.getName());
        }
    }

    @Override
    public void save() {
        for (PlayerData data : playerDataMap.values()) {
            data.save();
        }
    }

    private void handlePlayerJoin(Player player) {
        // Create or update cache
        PlayerData data = getOrCreate(player.getUniqueId(), player.getName());

        // Optional: update name if changed
        if (!player.getName().equals(data.getName())) {
            data.set("name", player.getName());
        }
    }


    // ============================================
    // Getters
    // ============================================

    public PlayerData get(UUID uuid) {
        return playerDataMap.get(uuid);
    }

    public PlayerData get(Player player) {
        return get(player.getUniqueId());
    }

    public PlayerData getOrCreate(Player player) {
        return getOrCreate(player.getUniqueId(), player.getName());
    }

    public PlayerData getOrCreate(UUID uuid, String name) {
        return playerDataMap.computeIfAbsent(uuid, k -> new PlayerData(uuid, name, this));
    }

    public boolean hasData(UUID uuid) {
        return playerDataMap.containsKey(uuid);
    }

    public void removeData(UUID uuid) {
        playerDataMap.remove(uuid);
    }

    public Collection<PlayerData> getAllCachedPlayerData() {
        return playerDataMap.values();
    }

    /*
    EVENT
     */
    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        handlePlayerJoin(e.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        // Optionally save immediately
        PlayerData pdata = get(player);
        if (pdata != null) pdata.save();
    }

}
