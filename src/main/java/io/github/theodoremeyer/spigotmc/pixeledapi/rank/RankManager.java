package io.github.theodoremeyer.spigotmc.pixeledapi.rank;

import io.github.theodoremeyer.spigotmc.pixeledapi.PixelAPI;
import io.github.theodoremeyer.spigotmc.pixeledapi.PixeledAPI;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.FileManager;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.player.PlayerData;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.player.PlayerDataStore;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;

import java.util.HashMap;
import java.util.UUID;

public class RankManager {

    private final PixeledAPI main;
    private final FileManager fileManager;

    private final HashMap<UUID, PermissionAttachment> perms = new HashMap<>();

    public RankManager(PixeledAPI main) {
        this.main = main;
        this.fileManager = PixelAPI.getFileManager(main);
    }

    // ============================================================
    // Set rank
    // ============================================================
    public void setRank(UUID uuid, Rank rank, boolean firstJoin) {

        PlayerDataStore pds = PixelAPI.getDataManager().getStore("player");
        PlayerData pd = pds.get(uuid);
        if (pd == null) {
            main.getLogger().warning("[RankManager] Cannot set rank for unknown player: " + uuid);
            return;
        }

        // Apply to PlayerData
        pd.set("rank.rank", rank.name());
        pd.save();

        // Admin system
        FileConfiguration admins = fileManager.getFile("admins.yml");
        if (rank == Rank.ADMIN) {
            admins.createSection(uuid.toString());
        } else {
            if (admins.contains(uuid.toString())) {
                admins.set(uuid.toString(), null);
            }
        }
        fileManager.saveFile("admins.yml", false);

        // Online? Apply permissions & nametag
        if (pds.get(uuid).getOfflinePlayer().isOnline() && !firstJoin) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                PermissionAttachment attachment =
                        perms.computeIfAbsent(uuid, u -> player.addAttachment(main));

                // Remove old perms
                for (String perm : getRank(uuid).getPermissions()) {
                    attachment.unsetPermission(perm);
                }

                // Add new perms
                for (String perm : rank.getPermissions()) {
                    attachment.setPermission(perm, true);
                }
            }
        }
    }

    // ============================================================
    // Get rank
    // ============================================================
    public Rank getRank(UUID uuid) {
        PlayerDataStore pds = PixelAPI.getDataManager().getStore("player");
        PlayerData pd = pds.get(uuid);
        if (pd == null) return Rank.GUEST;

        String rankName = pd.getString("rank.rank");
        if (rankName == null)
            return Rank.GUEST;

        try {
            return Rank.valueOf(rankName);
        } catch (Exception e) {
            main.getLogger().warning("[RankManager] Invalid stored rank '" + rankName + "' for " + uuid);
            return Rank.GUEST;
        }
    }

    public HashMap<UUID, PermissionAttachment> getPerms() {
        return perms;
    }
}
