package io.github.theodoremeyer.spigotmc.pixeledapi.module;

public enum ModuleType {
    BUILTIN,   // Core modules that ALWAYS load (Auth, Clock, Ping, Ranks, etc.)
    HOOK,      // Hook-related modules (VaultHook, FloodgateHook, ChunkyHook)
    CUSTOM,// External developer / addon modules
    SINGLE,
    API,
}
