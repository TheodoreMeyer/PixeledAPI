package io.github.theodoremeyer.spigotmc.pixeledapi.hook;

public interface IHook {

    /**
     * Human-readable name (Vault, Multiverse, LuckPerms, etc.)
     */
    String getName();

    /**
     * Is this hook currently available?
     */
    boolean isAvailable();

    /**
     * Is this hook required for the module to enable?
     */
    boolean isRequired();

    /**
     * Called once when the hook becomes available
     */
    default void onLoad() {}
}
