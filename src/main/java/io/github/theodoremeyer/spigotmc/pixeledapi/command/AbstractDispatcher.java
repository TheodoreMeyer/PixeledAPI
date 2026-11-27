package io.github.theodoremeyer.spigotmc.pixeledapi.command;

import io.github.theodoremeyer.spigotmc.pixeledapi.PixelAPI;
import io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations.Complete;
import io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations.Permission;
import io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations.Sub;
import io.github.theodoremeyer.spigotmc.pixeledapi.rank.Rank;
import io.github.theodoremeyer.spigotmc.pixeledapi.rank.RanksModule;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

public abstract class AbstractDispatcher {

    protected final String name;
    protected final AbstractDispatcher parent;

    private final CommandPermission branchPermission;

    /*
     * Names and aliases resolve to the same CommandNode.
     */
    private final Map<String, CommandNode> commands =
            new LinkedHashMap<>();

    /*
     * Nodes directly registered in this dispatcher.
     */
    private final Set<CommandNode> ownedNodes =
            Collections.newSetFromMap(new IdentityHashMap<>());

    protected AbstractDispatcher(
            String name,
            AbstractDispatcher parent,
            CommandPermission branchPermission
    ) {
        this.name = CommandNode.normalize(name);
        this.parent = parent;
        this.branchPermission = branchPermission == null
                ? CommandPermission.unrestricted()
                : branchPermission;

        registerBuiltInHelp();
    }

    // ---------------------------------------------------------------------
    // Registration
    // ---------------------------------------------------------------------

    private void registerBuiltInHelp() {
        CommandNode help = CommandNode.command(
                "help",
                null,
                null,
                null,
                "Shows available commands.",
                "",
                CommandPermission.unrestricted()
        );

        addNode(help);
    }

    /**
     * Registers all methods annotated with @Sub.
     *
     * All registered commands and aliases are owned by the supplied plugin.
     *
     * Registration is atomic: if validation fails, no commands from this
     * handler are registered.
     */
    public final void registerCommands(
            Plugin plugin,
            Object handler
    ) {
        Objects.requireNonNull(plugin, "plugin");
        Objects.requireNonNull(handler, "handler");

        List<Method> methods = Arrays.stream(
                        handler.getClass().getDeclaredMethods()
                )
                .filter(method -> method.isAnnotationPresent(Sub.class))
                .sorted(Comparator.comparing(Method::getName))
                .toList();

        Set<String> registeredNames = new HashSet<>(commands.keySet());

        /*
         * Validate the entire batch before inserting anything.
         */
        for (Method method : methods) {
            validateCommandMethod(method);
            validateCompletionAnnotations(method, handler);

            Sub sub = method.getAnnotation(Sub.class);

            Set<String> names = new LinkedHashSet<>();
            names.add(validateName(sub.value()));

            for (String alias : sub.aliases()) {
                names.add(validateName(alias));
            }

            for (String commandName : names) {
                if (!registeredNames.add(commandName)) {
                    throw new IllegalArgumentException(
                            "Command or alias '" + commandName
                                    + "' is already registered in /"
                                    + getFullPath()
                    );
                }
            }

            makeAccessible(method);
        }

        /*
         * All methods and names have passed validation.
         */
        for (Method method : methods) {
            registerMethod(
                    plugin,
                    handler,
                    method,
                    method.getAnnotation(Sub.class)
            );
        }
    }

    private void registerMethod(
            Plugin plugin,
            Object handler,
            Method method,
            Sub sub
    ) {
        String commandName = validateName(sub.value());

        Permission annotation =
                method.getAnnotation(Permission.class);

        CommandPermission permission = annotation == null
                ? CommandPermission.unrestricted()
                : new CommandPermission(
                annotation.node(),
                annotation.rank(),
                annotation.allowedSenders()
        );

        CommandNode node = CommandNode.command(
                commandName,
                plugin,
                handler,
                method,
                sub.description(),
                sub.usage(),
                permission
        );

        for (String alias : sub.aliases()) {
            node.aliases.add(validateName(alias));
        }

        addNode(node);
    }

    private void addNode(CommandNode node) {
        commands.put(node.name, node);

        for (String alias : node.aliases) {
            commands.put(alias, node);
        }

        if (node.hasOwners()) {
            ownedNodes.add(node);
        }
    }

    private String validateName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Command names cannot be blank"
            );
        }

        String normalized = CommandNode.normalize(value);

        /*
         * Multi-word command names are supported, but each individual
         * word must be a valid command label.
         */
        if (!normalized.matches(
                "[a-z0-9_-]+(?: [a-z0-9_-]+)*"
        )) {
            throw new IllegalArgumentException(
                    "Invalid command name: " + value
            );
        }

        return normalized;
    }

    private void validateCommandMethod(Method method) {
        Class<?>[] parameters = method.getParameterTypes();

        if (parameters.length != 2
                || parameters[0] != CommandSender.class
                || parameters[1] != String[].class) {
            throw new IllegalArgumentException(
                    "Command method "
                            + method.getDeclaringClass().getName()
                            + "#" + method.getName()
                            + " must have signature "
                            + "(CommandSender, String[])"
            );
        }

        Class<?> returnType = method.getReturnType();

        if (returnType != boolean.class
                && returnType != Boolean.class
                && returnType != void.class) {
            throw new IllegalArgumentException(
                    "Command method " + method.getName()
                            + " must return boolean, Boolean, or void"
            );
        }
    }

    private Method makeAccessible(Method method) {
        if (!method.trySetAccessible()) {
            throw new IllegalArgumentException(
                    "Cannot access command method: " + method
            );
        }

        return method;
    }

    // ---------------------------------------------------------------------
    // Nested dispatchers
    // ---------------------------------------------------------------------

    /**
     * Creates or retrieves a nested dispatcher.
     *
     * If the branch already exists, the supplied plugin becomes another
     * owner of that branch.
     */
    public final NestedDispatcher nestedDispatcher(
            Plugin plugin,
            String name
    ) {
        return nestedDispatcher(
                plugin,
                name,
                CommandPermission.unrestricted()
        );
    }

    /**
     * Creates or retrieves a nested dispatcher with inherited permissions.
     *
     * The permission supplied when the branch is first created is retained.
     * Retrieving an existing branch does not replace its permission.
     */
    public final NestedDispatcher nestedDispatcher(
            Plugin plugin,
            String name,
            CommandPermission permission
    ) {
        Objects.requireNonNull(plugin, "plugin");

        String key = validateName(name);

        if (key.contains(" ")) {
            throw new IllegalArgumentException(
                    "Nested dispatcher names must be a single word"
            );
        }

        CommandNode existing = commands.get(key);

        if (existing != null) {
            if (!existing.isNested()) {
                throw new IllegalArgumentException(
                        "'" + key + "' is already registered as a command"
                );
            }

            existing.addOwner(plugin);

            return (NestedDispatcher) existing.nested;
        }

        NestedDispatcher nested = new NestedDispatcher(
                key,
                this,
                permission
        );

        CommandNode node = CommandNode.nested(
                key,
                plugin,
                nested,
                permission
        );

        addNode(node);

        return nested;
    }

    // ---------------------------------------------------------------------
    // Unregistration
    // ---------------------------------------------------------------------

    /**
     * Recursively removes all command contributions belonging to a plugin.
     *
     * Commands contributed by other plugins are retained.
     */
    public final void unregisterCommands(Plugin plugin) {
        Objects.requireNonNull(plugin, "plugin");

        Iterator<CommandNode> iterator = ownedNodes.iterator();

        while (iterator.hasNext()) {
            CommandNode node = iterator.next();

            if (node.isNested()) {
                node.nested.unregisterCommands(plugin);
                node.removeOwner(plugin);

                if (!node.hasOwners()
                        && node.nested.canBeRemoved()) {
                    removeNode(node);
                    iterator.remove();
                }

                continue;
            }

            if (node.isOwnedBy(plugin)) {
                removeNode(node);
                iterator.remove();
            }
        }
    }

    private void removeNode(CommandNode node) {
        commands.entrySet().removeIf(
                entry -> entry.getValue() == node
        );
    }

    boolean canBeRemoved() {
        return ownedNodes.isEmpty();
    }

    boolean hasContributions() {
        return !ownedNodes.isEmpty();
    }

    // ---------------------------------------------------------------------
    // Command resolution
    // ---------------------------------------------------------------------

    private ResolvedCommand resolve(String[] args) {
        CommandNode match = null;
        int matchedWords = 0;

        StringBuilder candidate = new StringBuilder();

        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                candidate.append(' ');
            }

            candidate.append(args[i].toLowerCase(Locale.ROOT));

            CommandNode node = commands.get(candidate.toString());

            if (node != null) {
                match = node;
                matchedWords = i + 1;
            }
        }

        return match == null
                ? null
                : new ResolvedCommand(match, matchedWords);
    }

    // ---------------------------------------------------------------------
    // Execution
    // ---------------------------------------------------------------------

    final boolean execute(
            CommandSender sender,
            String[] args
    ) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        ResolvedCommand resolved = resolve(args);

        if (resolved == null) {
            sender.sendMessage(
                    ChatColor.RED + "Unknown subcommand."
            );

            sendHelp(sender);
            return true;
        }

        CommandNode node = resolved.node();

        if (!canUse(sender, node)) {
            sender.sendMessage(
                    ChatColor.RED
                            + "You do not have permission to use this command."
            );

            return true;
        }

        String[] remaining = Arrays.copyOfRange(
                args,
                resolved.matchedWords(),
                args.length
        );

        if (node.isNested()) {
            if (remaining.length == 0) {
                node.nested.sendHelp(sender);
            } else {
                node.nested.execute(sender, remaining);
            }

            return true;
        }

        if (node.isBuiltIn()) {
            sendHelp(sender);
            return true;
        }

        try {
            Object result = node.method.invoke(
                    node.handler,
                    sender,
                    remaining
            );

            if (result instanceof Boolean success && !success) {
                sendUsage(sender, node);
            }

        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause() == null
                    ? exception
                    : exception.getCause();

            Bukkit.getLogger().severe(
                    "Error executing command /" + getFullPath()
                            + " " + node.name
            );

            cause.printStackTrace();

            sender.sendMessage(
                    ChatColor.RED
                            + "An internal error occurred while executing this command."
            );

        } catch (ReflectiveOperationException exception) {
            Bukkit.getLogger().severe(
                    "Could not invoke command method " + node.method
            );

            exception.printStackTrace();

            sender.sendMessage(
                    ChatColor.RED
                            + "An internal error occurred while executing this command."
            );
        }

        return true;
    }

    private void sendUsage(
            CommandSender sender,
            CommandNode node
    ) {
        String usage = node.usage.isBlank()
                ? node.name
                : node.usage;

        sender.sendMessage(
                ChatColor.RED + "Usage: /" + getFullPath()
                        + " " + usage
        );
    }

    // ---------------------------------------------------------------------
    // Permissions
    // ---------------------------------------------------------------------

    private boolean canUse(
            CommandSender sender,
            CommandNode node
    ) {
        if (node.isNested()) {
            return node.nested.canUseBranch(sender);
        }

        return canUseBranch(sender)
                && canUsePermission(sender, node.permission);
    }

    /**
     * Checks this dispatcher's branch permission and all ancestor
     * branch permissions.
     */
    private boolean canUseBranch(CommandSender sender) {
        if (parent != null && !parent.canUseBranch(sender)) {
            return false;
        }

        return canUsePermission(sender, branchPermission);
    }

    private boolean canUsePermission(
            CommandSender sender,
            CommandPermission permission
    ) {
        boolean senderAllowed = permission.getAllowedSenders()
                .stream()
                .anyMatch(type -> type.matches(sender));

        if (!senderAllowed) {
            return false;
        }

        String permissionNode = permission.getNode();

        if (!permissionNode.isBlank()
                && !sender.hasPermission(permissionNode)) {
            return false;
        }

        Rank senderRank = getSenderRank(sender);

        return senderRank.getLevel()
                >= permission.getRank().getLevel();
    }

    private Rank getSenderRank(CommandSender sender) {
        if (sender instanceof Player player) {
            RanksModule ranksModule =
                    PixelAPI.getModule(RanksModule.class);

            if (ranksModule == null) {
                return Rank.GUEST;
            }

            Rank rank = ranksModule.getRank(player.getUniqueId());

            return rank == null ? Rank.GUEST : rank;
        }

        if (sender instanceof org.bukkit.command.ConsoleCommandSender) {
            return Rank.OWNER;
        }

        return Rank.ADMIN;
    }

    // ---------------------------------------------------------------------
    // Tab completion
    // ---------------------------------------------------------------------

    final List<String> complete(
            CommandSender sender,
            String[] args
    ) {
        if (args.length == 0) {
            return List.of();
        }

        /*
         * First try to resolve an existing command path.
         *
         * If a command is resolved, completion is delegated to its
         * handler or nested dispatcher.
         */
        ResolvedCommand resolved = resolve(args);

        if (resolved != null) {
            CommandNode node = resolved.node();

            if (!canUse(sender, node)) {
                return List.of();
            }

            String[] remaining = Arrays.copyOfRange(
                    args,
                    resolved.matchedWords(),
                    args.length
            );

            if (node.isNested()) {
                if (remaining.length == 0) {
                    return node.nested.complete(sender, new String[]{""});
                }

                return node.nested.complete(sender, remaining);
            }

            if (node.isBuiltIn()) {
                return List.of();
            }

            return completeMethod(sender, node, remaining);
        }

        /*
         * No exact command path matched. Suggest matching command names
         * and aliases at this dispatcher level.
         */
        String partial = args[0].toLowerCase(Locale.ROOT);

        return commands.entrySet()
                .stream()
                .filter(entry -> entry.getKey().startsWith(partial))
                .filter(entry -> canUse(sender, entry.getValue()))
                .map(Map.Entry::getKey)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    private List<String> completeMethod(
            CommandSender sender,
            CommandNode node,
            String[] args
    ) {
        List<String> suggestions = new ArrayList<>();

        for (Complete completion :
                node.method.getAnnotationsByType(Complete.class)) {

            /*
             * Dynamic providers receive every argument, including
             * the currently typed partial argument.
             */
            if (!completion.provider().isBlank()) {
                suggestions.addAll(
                        invokeProvider(node, completion.provider(), args)
                );

                continue;
            }

            /*
             * Static completions only apply to their specified
             * zero-based argument position.
             */
            if (completion.argument() != args.length - 1) {
                continue;
            }

            suggestions.addAll(
                    Arrays.asList(completion.value())
            );

            switch (completion.type()) {
                case ONLINE_PLAYERS -> suggestions.addAll(
                        Bukkit.getOnlinePlayers()
                                .stream()
                                .map(Player::getName)
                                .toList()
                );

                case OFFLINE_PLAYERS -> {
                    Set<UUID> onlineIds =
                            Bukkit.getOnlinePlayers()
                                    .stream()
                                    .map(Player::getUniqueId)
                                    .collect(Collectors.toSet());

                    suggestions.addAll(
                            Arrays.stream(Bukkit.getOfflinePlayers())
                                    .filter(player ->
                                            !onlineIds.contains(
                                                    player.getUniqueId()
                                            )
                                    )
                                    .map(OfflinePlayer::getName)
                                    .filter(Objects::nonNull)
                                    .toList()
                    );
                }

                case BOTH -> suggestions.addAll(
                        Arrays.stream(Bukkit.getOfflinePlayers())
                                .map(OfflinePlayer::getName)
                                .filter(Objects::nonNull)
                                .toList()
                );

                case NONE -> {
                }
            }
        }

        String partial = args.length == 0
                ? ""
                : args[args.length - 1].toLowerCase(Locale.ROOT);

        return suggestions.stream()
                .filter(Objects::nonNull)
                .filter(value ->
                        value.toLowerCase(Locale.ROOT).startsWith(partial)
                )
                .distinct()
                .sorted()
                .toList();
    }

    private List<String> invokeProvider(
            CommandNode node,
            String providerName,
            String[] args
    ) {
        try {
            Method provider = findProvider(
                    node.handler.getClass(),
                    providerName
            );

            if (provider == null) {
                throw new NoSuchMethodException(providerName);
            }

            Object result = provider.invoke(
                    node.handler,
                    (Object) args
            );

            if (!(result instanceof List<?> values)) {
                return List.of();
            }

            return values.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .toList();

        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause() == null
                    ? exception
                    : exception.getCause();

            Bukkit.getLogger().warning(
                    "Completion provider '" + providerName
                            + "' failed for /" + getFullPath()
            );

            cause.printStackTrace();

            return List.of();

        } catch (ReflectiveOperationException exception) {
            Bukkit.getLogger().warning(
                    "Could not invoke completion provider '"
                            + providerName + "' for /" + getFullPath()
            );

            exception.printStackTrace();

            return List.of();
        }
    }

    private void validateCompletionAnnotations(
            Method commandMethod,
            Object handler
    ) {
        for (Complete completion :
                commandMethod.getAnnotationsByType(Complete.class)) {

            if (completion.argument() < 0) {
                throw new IllegalArgumentException(
                        "Completion argument index cannot be negative"
                );
            }

            boolean hasProvider =
                    !completion.provider().isBlank();

            boolean hasStaticValues =
                    completion.value().length > 0
                            || completion.type() != Complete.Type.NONE;

            if (hasProvider && hasStaticValues) {
                throw new IllegalArgumentException(
                        "@Complete cannot combine a provider with "
                                + "static values or a completion type"
                );
            }

            if (!hasProvider) {
                continue;
            }

            Method provider = findProvider(
                    handler.getClass(),
                    completion.provider()
            );

            if (provider == null) {
                throw new IllegalArgumentException(
                        "Completion provider not found: "
                                + completion.provider()
                );
            }

            if (!List.class.isAssignableFrom(provider.getReturnType())) {
                throw new IllegalArgumentException(
                        "Completion provider must return List<String>: "
                                + provider.getName()
                );
            }

            if (!provider.trySetAccessible()) {
                throw new IllegalArgumentException(
                        "Cannot access completion provider: "
                                + provider.getName()
                );
            }
        }
    }

    private Method findProvider(
            Class<?> type,
            String providerName
    ) {
        Class<?> current = type;

        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredMethod(
                        providerName,
                        String[].class
                );
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }

        return null;
    }

    // ---------------------------------------------------------------------
    // Help
    // ---------------------------------------------------------------------

    final void sendHelp(CommandSender sender) {
        sender.sendMessage(
                ChatColor.GOLD + "Available commands for /"
                        + getFullPath() + ":"
        );

        Set<CommandNode> visible =
                Collections.newSetFromMap(new IdentityHashMap<>());

        visible.addAll(commands.values());

        visible.stream()
                .filter(node -> canUse(sender, node))
                .sorted(Comparator.comparing(node -> node.name))
                .forEach(node -> {
                    if (node.isBuiltIn()) {
                        return;
                    }

                    String description = node.description;

                    sender.sendMessage(
                            ChatColor.YELLOW
                                    + "/" + getFullPath()
                                    + " " + node.name
                                    + (
                                    description.isBlank()
                                            ? ""
                                            : ChatColor.GRAY
                                            + " - "
                                            + description
                            )
                    );
                });
    }

    // ---------------------------------------------------------------------
    // Accessors
    // ---------------------------------------------------------------------

    public final String getName() {
        return name;
    }

    public final String getFullPath() {
        if (parent == null) {
            return name;
        }

        return parent.getFullPath() + " " + name;
    }

    private record ResolvedCommand(
            CommandNode node,
            int matchedWords
    ) {
    }
}