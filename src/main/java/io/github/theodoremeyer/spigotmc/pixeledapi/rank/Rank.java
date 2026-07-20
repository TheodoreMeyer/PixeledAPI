package io.github.theodoremeyer.spigotmc.pixeledapi.rank;

import org.bukkit.ChatColor;

public enum Rank {
    OWNER(ChatColor.BLUE + "Owner ", 5, new String[]{"pixelcontrol.auth.admin", "*"}),
    ADMIN(ChatColor.RED + "Admin ", 4, new String[]{"minecraft.command.kick", "bukkit.broadcast.admin", "floodgate.news.receive"}),
    VIP(ChatColor.GOLD + "VIP", 3, new String[]{}),
    TRUSTED(ChatColor.DARK_GREEN + "Trusted", 2, new String[]{}),
    HOST(ChatColor.WHITE + "Host", 2, new String[]{}),
    MEMBER(ChatColor.GREEN + "Player ", 2, new String[]{}),
    GUEST(ChatColor.YELLOW + "Guest ", 0, new String[]{}),
    FOLLOWED(ChatColor.LIGHT_PURPLE + "Followed ", 1,  new String[]{});

    private String display;
    private String[] permissions;
    private int level;

    Rank(String display, int level, String[] permissions) {
        this.display = display;
        this.level = level;
        this.permissions = permissions;
    }

    public String getDisplay() { return display; }
    public int getLevel() { return level; }
    public String[] getPermissions() { return permissions; }
}
