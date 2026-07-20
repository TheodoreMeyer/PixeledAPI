package io.github.theodoremeyer.spigotmc.pixeledapi.event;

import io.github.theodoremeyer.spigotmc.pixeledapi.hook.IHook;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class HookFailEvent extends Event {

    private static final HandlerList handlers = new HandlerList();
    private final IHook hook;

    public HookFailEvent(IHook hook) {
        this.hook = hook;
    }

    public IHook getHook() {
        return hook;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }
}
