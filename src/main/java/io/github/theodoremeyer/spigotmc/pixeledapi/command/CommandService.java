package io.github.theodoremeyer.spigotmc.pixeledapi.command;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class CommandService {

    private final Map<String, CommandRegistration> commands =
            new HashMap<>();

    /**
     * Registers a new root command.
     *
     * Throws if another plugin has already registered this root command.
     */
    public synchronized CommandDispatcher register(
            String rootCommand,
            JavaPlugin plugin
    ) {
        return register(rootCommand, plugin, false);
    }

    /**
     * Registers a root command or attaches another plugin's Bukkit
     * PluginCommand to an existing dispatcher.
     *
     * @param rootCommand root command without a leading slash
     * @param plugin      plugin declaring the command in plugin.yml
     * @param allowExisting whether an existing dispatcher may be shared
     */
    public synchronized CommandDispatcher register(
            String rootCommand,
            JavaPlugin plugin,
            boolean allowExisting
    ) {
        Objects.requireNonNull(plugin, "plugin");

        String key = normalizeRoot(rootCommand);

        CommandRegistration existing = commands.get(key);

        if (existing != null) {
            /*
             * Repeated registration by the same plugin is idempotent.
             */
            if (existing.bindings.containsKey(plugin)) {
                return existing.dispatcher;
            }

            if (!allowExisting) {
                throw new IllegalStateException(
                        "Command '" + key + "' is already registered"
                );
            }

            PluginCommand pluginCommand = getPluginCommand(
                    plugin,
                    key
            );

            attach(existing, plugin, pluginCommand);

            return existing.dispatcher;
        }

        PluginCommand pluginCommand = getPluginCommand(
                plugin,
                key
        );

        CommandDispatcher dispatcher =
                new CommandDispatcher(key);

        CommandRegistration registration =
                new CommandRegistration(dispatcher);

        /*
         * Attach first. Only publish the registration after the binding
         * has been successfully installed.
         */
        attach(registration, plugin, pluginCommand);

        commands.put(key, registration);

        return dispatcher;
    }

    /**
     * Retrieves an existing root dispatcher.
     *
     * Returns null if the command has not been registered.
     */
    public synchronized CommandDispatcher get(String rootCommand) {
        if (rootCommand == null || rootCommand.isBlank()) {
            return null;
        }

        CommandRegistration registration =
                commands.get(normalizeRoot(rootCommand));

        return registration == null
                ? null
                : registration.dispatcher;
    }

    public synchronized boolean hasCommand(String rootCommand) {
        return get(rootCommand) != null;
    }

    /**
     * Removes one plugin's contributions and its Bukkit command binding
     * for a particular root command.
     */
    public synchronized void unregister(
            String rootCommand,
            JavaPlugin plugin
    ) {
        Objects.requireNonNull(plugin, "plugin");

        String key = normalizeRoot(rootCommand);

        CommandRegistration registration = commands.get(key);

        if (registration == null) {
            return;
        }

        registration.dispatcher.unregisterCommands(plugin);

        CommandBinding binding =
                registration.bindings.remove(plugin);

        if (binding != null) {
            binding.restore();
        }

        removeIfUnused(key, registration);
    }

    /**
     * Removes all contributions and bindings belonging to a plugin.
     */
    public synchronized void unregisterAll(JavaPlugin plugin) {
        Objects.requireNonNull(plugin, "plugin");

        Iterator<Map.Entry<String, CommandRegistration>> iterator =
                commands.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<String, CommandRegistration> entry =
                    iterator.next();

            CommandRegistration registration = entry.getValue();

            registration.dispatcher.unregisterCommands(plugin);

            CommandBinding binding =
                    registration.bindings.remove(plugin);

            if (binding != null) {
                binding.restore();
            }

            if (registration.bindings.isEmpty()
                    && !registration.dispatcher.hasContributions()) {
                iterator.remove();
            }
        }
    }

    private PluginCommand getPluginCommand(
            JavaPlugin plugin,
            String rootCommand
    ) {
        PluginCommand command = plugin.getCommand(rootCommand);

        if (command == null) {
            throw new IllegalArgumentException(
                    "Plugin '" + plugin.getName()
                            + "' does not declare command '"
                            + rootCommand + "' in its plugin.yml"
            );
        }

        return command;
    }

    private void attach(
            CommandRegistration registration,
            JavaPlugin plugin,
            PluginCommand pluginCommand
    ) {
        CommandBinding binding = new CommandBinding(
                pluginCommand,
                pluginCommand.getExecutor(),
                pluginCommand.getTabCompleter()
        );

        pluginCommand.setExecutor(registration.dispatcher);
        pluginCommand.setTabCompleter(registration.dispatcher);

        registration.bindings.put(plugin, binding);
    }

    private void removeIfUnused(
            String key,
            CommandRegistration registration
    ) {
        if (registration.bindings.isEmpty()
                && !registration.dispatcher.hasContributions()) {
            commands.remove(key);
        }
    }

    private String normalizeRoot(String rootCommand) {
        if (rootCommand == null || rootCommand.isBlank()) {
            throw new IllegalArgumentException(
                    "Root command cannot be null or blank"
            );
        }

        String key = rootCommand.trim().toLowerCase(Locale.ROOT);

        if (!key.matches("[a-z0-9_-]+")) {
            throw new IllegalArgumentException(
                    "Invalid root command: " + rootCommand
            );
        }

        return key;
    }

    private static final class CommandRegistration {

        private final CommandDispatcher dispatcher;

        private final Map<JavaPlugin, CommandBinding> bindings =
                new IdentityHashMap<>();

        private CommandRegistration(CommandDispatcher dispatcher) {
            this.dispatcher = dispatcher;
        }
    }

    private record CommandBinding(PluginCommand command, CommandExecutor previousExecutor,
                                  TabCompleter previousCompleter) {

        private void restore() {
                command.setExecutor(previousExecutor);
                command.setTabCompleter(previousCompleter);
            }
        }
}