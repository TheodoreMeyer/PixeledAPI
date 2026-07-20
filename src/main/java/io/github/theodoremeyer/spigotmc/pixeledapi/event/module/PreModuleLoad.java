package io.github.theodoremeyer.spigotmc.pixeledapi.event.module;

import io.github.theodoremeyer.spigotmc.pixeledapi.module.ModuleManager;
import io.github.theodoremeyer.spigotmc.pixeledapi.module.Module;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PreModuleLoad extends Event {

    private static final HandlerList handlers = new HandlerList();

    private final ModuleManager moduleManager;

    public PreModuleLoad(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

   public void addModule(Module module) {
        moduleManager.registerModule(module);
   }
}
