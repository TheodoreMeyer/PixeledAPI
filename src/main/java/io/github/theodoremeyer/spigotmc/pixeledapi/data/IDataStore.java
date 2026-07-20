package io.github.theodoremeyer.spigotmc.pixeledapi.data;

public interface IDataStore {

    /**
     * Load the data from storage
     */
    void load();

    /**
     * Save the data to storage
     */
    void save();
}
