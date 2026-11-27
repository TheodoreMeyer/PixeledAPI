package io.github.theodoremeyer.spigotmc.pixeledapi.command;

public final class NestedDispatcher extends AbstractDispatcher {

    NestedDispatcher(
            String name,
            AbstractDispatcher parent,
            CommandPermission permission
    ) {
        super(name, parent, permission);
    }
}