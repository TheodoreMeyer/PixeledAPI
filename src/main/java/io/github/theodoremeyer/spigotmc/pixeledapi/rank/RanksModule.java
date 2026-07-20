package io.github.theodoremeyer.spigotmc.pixeledapi.rank;

import io.github.theodoremeyer.spigotmc.pixeledapi.PixeledAPI;
import io.github.theodoremeyer.spigotmc.pixeledapi.module.Module;
import io.github.theodoremeyer.spigotmc.pixeledapi.module.ModuleInfo;
import io.github.theodoremeyer.spigotmc.pixeledapi.module.ModuleType;
import org.bukkit.OfflinePlayer;

import java.util.UUID;

public class RanksModule extends Module {

    private final RankManager rankManager;

    public RanksModule(PixeledAPI plugin) {
        super(plugin);
        this.rankManager = new RankManager(plugin);
    }

    @Override
    public ModuleInfo getInfo() {
        return new ModuleInfo(
                "ranks",
                "Ranks Module",
                "1.0.0",
                "Manages player ranks",
                ModuleType.BUILTIN
        );
    }


    @Override
    public void onEnable() {
        setupConfig();
        plugin.getLogger().info("Loaded RankSystem");
    }

    @Override
    public void onDisable() {
        saveConfig();
    }

    public Rank getRank(UUID uniqueId) {
        return rankManager.getRank(uniqueId);
    }

    public RankManager getRankManager() { return rankManager; }

    public boolean isAdmin(OfflinePlayer player) { return getRank(player.getUniqueId()).getLevel() >= Rank.ADMIN.getLevel(); }
}
