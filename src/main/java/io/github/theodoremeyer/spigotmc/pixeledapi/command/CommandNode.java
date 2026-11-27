package io.github.theodoremeyer.spigotmc.pixeledapi.command;

import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

final class CommandNode {

    final String name;

    final Set<String> aliases = new LinkedHashSet<>();

    final Object handler;
    final Method method;

    final String description;
    final String usage;

    final CommandPermission permission;

    final AbstractDispatcher nested;

    private final Set<Plugin> owners =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private CommandNode(
            String name,
            Plugin owner,
            Object handler,
            Method method,
            String description,
            String usage,
            CommandPermission permission,
            AbstractDispatcher nested
    ) {
        this.name = normalize(name);

        if (owner != null) {
            owners.add(owner);
        }

        this.handler = handler;
        this.method = method;
        this.description = description == null ? "" : description;
        this.usage = usage == null ? "" : usage;
        this.permission = permission == null
                ? CommandPermission.unrestricted()
                : permission;

        this.nested = nested;
    }

    static CommandNode command(
            String name,
            Plugin owner,
            Object handler,
            Method method,
            String description,
            String usage,
            CommandPermission permission
    ) {
        return new CommandNode(
                name,
                owner,
                handler,
                method,
                description,
                usage,
                permission,
                null
        );
    }

    static CommandNode nested(
            String name,
            Plugin owner,
            AbstractDispatcher dispatcher,
            CommandPermission permission
    ) {
        return new CommandNode(
                name,
                owner,
                null,
                null,
                "",
                "",
                permission,
                dispatcher
        );
    }

    boolean isNested() {
        return nested != null;
    }

    boolean isBuiltIn() {
        return owners.isEmpty()
                && handler == null
                && method == null
                && nested == null;
    }

    void addOwner(Plugin plugin) {
        owners.add(plugin);
    }

    void removeOwner(Plugin plugin) {
        owners.remove(plugin);
    }

    boolean hasOwners() {
        return !owners.isEmpty();
    }

    boolean isOwnedBy(Plugin plugin) {
        return owners.contains(plugin);
    }

    static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }
}