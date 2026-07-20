package io.github.theodoremeyer.spigotmc.pixeledapi.event.module;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ModuleDisableEvent extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final Module module;

    public ModuleDisableEvent(Module module) { this.module = module; }

    public Module getModule() { return module; }

    @Override
    public HandlerList getHandlers() { return handlers; }
}
