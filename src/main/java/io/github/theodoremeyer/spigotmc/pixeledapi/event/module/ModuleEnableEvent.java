package io.github.theodoremeyer.spigotmc.pixeledapi.event.module;

import io.github.theodoremeyer.spigotmc.pixeledapi.module.Module;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ModuleEnableEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    private final Module  module;
    private final boolean enabled;

    public ModuleEnableEvent(Module  module) {
        super(false);
        this.module = module;
        this.enabled = module.isEnabled();
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public Module  getModule() { return module; }
    public boolean getEnabled() { return enabled; }
}
