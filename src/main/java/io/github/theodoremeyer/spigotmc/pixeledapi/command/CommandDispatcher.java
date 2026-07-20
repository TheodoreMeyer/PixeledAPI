package io.github.theodoremeyer.spigotmc.pixeledapi.command;

import io.github.theodoremeyer.spigotmc.pixeledapi.PixelAPI;
import io.github.theodoremeyer.spigotmc.pixeledapi.PixeledAPI;
import io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations.Permission;
import io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations.Complete;
import io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations.Sub;
import io.github.theodoremeyer.spigotmc.pixeledapi.rank.Rank;
import io.github.theodoremeyer.spigotmc.pixeledapi.rank.RanksModule;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

public class CommandDispatcher implements CommandExecutor, TabCompleter {

    private final Map<String, Method> commandMethods = new HashMap<>();
    private final Map<String, Object> commandHandlers = new HashMap<>();

    private final String baseCommand;
    private final String fullCommandPath;

    public CommandDispatcher(String baseCommand, String fullCommandPath) {
        this.baseCommand = baseCommand;
        this.fullCommandPath = fullCommandPath;
        registerDefaultHelp(); // Automatically add /help subcommand
    }

    /** Register default /help command */
    private void registerDefaultHelp() {
        registerCommands(new Object() {
            @Sub(value = "help", description = "Show help message")
            public boolean help(CommandSender sender, String[] args) {
                sendHelp(sender);
                return true;
            }
        });
    }

    /** Register the handler object with @Sub methods */
    public void registerCommands(Object handler) {
        for (Method m : handler.getClass().getDeclaredMethods()) {
            if (m.isAnnotationPresent(Sub.class)) {
                Sub sub = m.getAnnotation(Sub.class);
                String key = sub.value().toLowerCase();
                commandMethods.put(key, m);
                commandHandlers.put(key, handler);

                // Register aliases
                if (sub.aliases() != null) {
                    for (String alias : sub.aliases()) {
                        commandMethods.put(alias.toLowerCase(), m);
                        commandHandlers.put(alias.toLowerCase(), handler);
                    }
                }
            }
        }
    }

    public void unregisterCommands(Object handler) {
        commandHandlers.entrySet().removeIf(entry -> {
            if (entry.getValue().equals(handler)) {
                commandMethods.remove(entry.getKey());
                return true;
            }
            return false;
        });
    }

    public void unregisterCommand(Object handler, String subcommand) {
        final String targetSubcommand = subcommand.toLowerCase(); // make final
        commandHandlers.entrySet().removeIf(entry -> {
            if (entry.getValue().equals(handler) && entry.getKey().equals(targetSubcommand)) {
                commandMethods.remove(entry.getKey());
                return true;
            }
            return false;
        });
    }


    public void unregisterCommands(Class<?> handlerClass) {
        commandHandlers.entrySet().removeIf(entry -> {
            if (entry.getValue().getClass().equals(handlerClass)) {
                commandMethods.remove(entry.getKey());
                return true;
            }
            return false;
        });
    }

    /** Execute command externally */
    public boolean execute(CommandSender sender, String[] args) {
        return onCommand(sender, null, "", args);
    }

    /** Send a dynamic help message for this dispatcher */
    public void sendHelp(CommandSender sender) {
        sender.sendMessage("§6--- Help for /" + fullCommandPath + " ---");

        commandMethods.entrySet().stream()
                .filter(entry -> !entry.getKey().contains(" "))
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    String name = entry.getKey();
                    Method method = entry.getValue();
                    if (!canUse(sender, method)) return;

                    Sub sub = method.getAnnotation(Sub.class);
                    String usage;
                    if (sub.usage().isEmpty()) {
                        usage = "/" + fullCommandPath + " " + name;
                    } else {
                        if (sub.usage().startsWith("/")) {
                            usage = sub.usage(); // allow absolute override
                        } else {
                            usage = "/" + fullCommandPath + " " + sub.usage();
                        }
                    }

                    sender.sendMessage("§e" + usage + " §7- " + sub.description());
                });

        sender.sendMessage("§6------------------------");
    }

    private void sendSubUsage(CommandSender sender, String subName, Method method) {
        Sub sub = method.getAnnotation(Sub.class);
        if (sub == null) return;

        String usage;
        if (sub.usage().isEmpty()) {
            usage = "/" + fullCommandPath + " " + subName;
        } else {
            usage = sub.usage().startsWith("/") ? sub.usage() : "/" + fullCommandPath + " " + sub.usage();
        }

        sender.sendMessage("§cUsage: §e" + usage);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subName = args[0].toLowerCase();
        if (args.length > 1) {
            String combined = subName + " " + args[1].toLowerCase();
            if (commandMethods.containsKey(combined)) subName = combined;
        }

        Method method = commandMethods.get(subName);
        Object handler = commandHandlers.get(subName);

        if (method == null) {
            sender.sendMessage("§cUnknown subcommand: " + subName);
            sendHelp(sender);
            return true;
        }

        // Nested dispatcher support
        if (handler instanceof CommandDispatcher subDispatcher) {
            String[] newArgs = Arrays.copyOfRange(args, 1, args.length);
            if (newArgs.length == 0 || newArgs[0].equalsIgnoreCase("help")) {
                subDispatcher.sendHelp(sender);
                return true;
            }
            return subDispatcher.execute(sender, newArgs);
        }

        // Permission & rank checks
        Permission permAnn = method.getAnnotation(Permission.class);
        if (permAnn != null && !checkPermission(sender, permAnn)) return true;

        // Execute the method
        try {
            // How many "words" in the subcommand? e.g., "bounty list" → 2
            int consumed = subName.split(" ").length;

            // Remove the subcommand words from args before passing to the method
            String[] trimmedArgs = Arrays.copyOfRange(args, consumed, args.length);

            Object result = method.invoke(handler, sender, trimmedArgs);

            // If the method returns false, send usage automatically
            if (result instanceof Boolean b && !b) {
                sendSubUsage(sender, subName, method);
                return true;
            }
            return true;

        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
            sender.sendMessage("§cAn error occurred while executing the command!");
            return true;
        }

    }

    private boolean checkPermission(CommandSender sender, Permission permAnn) {
        if (!permAnn.node().isEmpty() && !sender.hasPermission(permAnn.node())) {
            sender.sendMessage("§cYou do not have permission to run this command!");
            return false;
        }

        Rank required = permAnn.rank();
        Rank playerRank = null;

        // If the sender is a player, get their rank
        if (sender instanceof Player p) {
            playerRank = PixelAPI.getModule(RanksModule.class).getRank(p.getUniqueId());
        } else if (sender instanceof ConsoleCommandSender) {
            playerRank = Rank.OWNER;// Console should always have the highest rank
        }

        // If the sender is not a player or console, treat it as admin
        if (playerRank == null) {
            playerRank = Rank.ADMIN;
        }

        if (playerRank.getLevel() < required.getLevel()) {
            sender.sendMessage("§cYour rank is too low to run this command!");
            return false;
        }

        boolean allowed = false;
        for (SenderType type : permAnn.allowedSenders()) {
            switch (type) {
                case PLAYER -> { if (sender instanceof Player) allowed = true; }
                case CONSOLE -> { if (!(sender instanceof Player) && !(sender instanceof BlockCommandSender)) allowed = true; }
                case COMMAND_BLOCK -> { if (sender instanceof BlockCommandSender) allowed = true; }
                case ANY -> allowed = true;
            }
            if (allowed) break;
        }

        if (!allowed) {
            sender.sendMessage("§cYou cannot run this command from your current sender type!");
            return false;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {

        // Handle sub-dispatchers first (like nested commands)
        if (args.length > 1) {
            String key = resolveCommandKey(args);
            if (key != null) {
                Object handler = commandHandlers.get(key);
                if (handler instanceof CommandDispatcher subDispatcher) {
                    // Pass remaining args to sub-dispatcher
                    int consumed = key.split(" ").length;
                    String[] newArgs = Arrays.copyOfRange(args, consumed, args.length);
                    return subDispatcher.onTabComplete(sender, command, alias, newArgs);
                }
            }
        }

        // Suggest top-level commands when only first arg is typed
        if (args.length == 1) {
            String input = args[0].toLowerCase();
            return commandMethods.entrySet().stream()
                    .filter(e -> canUse(sender, e.getValue()))
                    .map(Map.Entry::getKey)
                    .map(k -> k.split(" ")[0]) // show only first part
                    .filter(s -> s.startsWith(input))
                    .distinct()
                    .sorted()
                    .toList();
        }

        // Determine which command key matches the typed args
        String key = resolveCommandKey(args);
        if (key == null) return List.of();

        Method method = commandMethods.get(key);
        if (method == null || !canUse(sender, method)) return List.of();

        Complete comp = method.getAnnotation(Complete.class);
        if (comp == null) return List.of();

        // Determine which argument we're completing (skip command words)
        int consumed = key.split(" ").length;
        if (args.length <= consumed) return List.of();

        String input = args[args.length - 1].toLowerCase();

        // Handle literal completions first
        if (comp.type() == Complete.Type.NONE && comp.value().length > 0) {
            return Arrays.stream(comp.value())
                    .filter(s -> s.toLowerCase().startsWith(input))
                    .sorted()
                    .toList();
        }

        // Handle dynamic completions
        return switch (comp.type()) {
            case ONLINE_PLAYERS -> Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(s -> s.toLowerCase().startsWith(input))
                    .sorted()
                    .toList();

            case OFFLINE_PLAYERS -> Arrays.stream(Bukkit.getOfflinePlayers())
                    .map(p -> p.getName() == null ? "" : p.getName())
                    .filter(s -> s.toLowerCase().startsWith(input))
                    .sorted()
                    .toList();

            case BOTH -> {
                Set<String> names = new HashSet<>();
                Bukkit.getOnlinePlayers().forEach(p -> names.add(p.getName()));
                for (OfflinePlayer p : Bukkit.getOfflinePlayers()) if (p.getName() != null) names.add(p.getName());
                yield names.stream()
                        .filter(s -> s.toLowerCase().startsWith(input))
                        .sorted()
                        .toList();
            }

            default -> List.of();
        };
    }

    private String resolveCommandKey(String[] args) {
        if (args.length == 0) return null;

        String bestMatch = null;
        int bestLength = 0;

        for (String key : commandMethods.keySet()) {
            String[] keyParts = key.split(" ");
            if (keyParts.length > args.length) continue;

            boolean matches = true;
            for (int i = 0; i < keyParts.length; i++) {
                if (!keyParts[i].equalsIgnoreCase(args[i])) {
                    matches = false;
                    break;
                }
            }

            if (matches && keyParts.length > bestLength) {
                bestMatch = key;
                bestLength = keyParts.length;
            }
        }

        return bestMatch;
    }


    private boolean canUse(CommandSender sender, Method method) {
        Permission permAnn = method.getAnnotation(Permission.class);
        if (permAnn == null) return true;

        // Rank check
        Rank required = permAnn.rank();
        Rank playerRank = sender instanceof Player p
                ? PixelAPI.getModule(RanksModule.class).getRank(p.getUniqueId())
                : Rank.ADMIN;

        if (playerRank == null) playerRank = Rank.GUEST;
        if (playerRank.getLevel() < required.getLevel()) return false;

        // Permission node check
        if (!permAnn.node().isEmpty() && !sender.hasPermission(permAnn.node())) return false;

        // Sender type check
        for (SenderType type : permAnn.allowedSenders()) {
            switch (type) {
                case PLAYER -> {
                    if (sender instanceof Player) return true;
                }
                case CONSOLE -> {
                    if (sender instanceof ConsoleCommandSender) return true;
                }
                case COMMAND_BLOCK -> {
                    if (sender instanceof BlockCommandSender) return true;
                }
                case ANY -> {
                    return true;
                }
            }
        }

        return false;
    }
}
