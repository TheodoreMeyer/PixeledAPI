package io.github.theodoremeyer.spigotmc.pixeledapi.rpack;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.io.File;

public class ResourcePackCombinedEvent extends Event {
    private static final HandlerList handlers = new HandlerList();

    private final File zipFile;
    private final String version;

    public ResourcePackCombinedEvent(File zipFile, String version) {
        this.zipFile = zipFile;
        this.version = version;
    }

    public File getZipFile() { return zipFile; }
    public String getVersion() { return version; }

    @Override
    public HandlerList getHandlers() { return handlers; }
    public static HandlerList getHandlerList() { return handlers; }
}
