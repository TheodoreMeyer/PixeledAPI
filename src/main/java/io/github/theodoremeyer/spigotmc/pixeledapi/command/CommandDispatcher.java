package io.github.theodoremeyer.spigotmc.pixeledapi.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;

public final class CommandDispatcher extends AbstractDispatcher
        implements CommandExecutor, TabCompleter {

    CommandDispatcher(String rootCommand) {
        super(
                rootCommand,
                null,
                CommandPermission.unrestricted()
        );
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        return execute(sender, args);
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {
        return complete(sender, args);
    }
}