package io.github.theodoremeyer.spigotmc.pixeledapi.command;

import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public enum SenderType {

    PLAYER,
    CONSOLE,
    COMMAND_BLOCK,
    ANY;

    public boolean matches(CommandSender sender) {
        return switch (this) {
            case PLAYER -> sender instanceof Player;
            case CONSOLE -> sender instanceof ConsoleCommandSender;
            case COMMAND_BLOCK -> sender instanceof BlockCommandSender;
            case ANY -> true;
        };
    }
}