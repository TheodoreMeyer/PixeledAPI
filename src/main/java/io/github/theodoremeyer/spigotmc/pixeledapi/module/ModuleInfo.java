package io.github.theodoremeyer.spigotmc.pixeledapi.module;

public record ModuleInfo(
        String id,           // unique id
        String name,         // human-readable name
        String version,      // module version
        String description,// optional description
        ModuleType type
) {}
