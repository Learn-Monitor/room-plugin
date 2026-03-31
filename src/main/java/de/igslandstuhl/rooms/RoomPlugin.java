package de.igslandstuhl.rooms;

import de.igslandstuhl.database.plugins.Plugin;

public class RoomPlugin extends Plugin {
    private RoomPluginConfig config;

    @Override
    protected void onLoad() {
        System.out.println("Loading ExamplePlugin");
        config = new RoomPluginConfig(this);
        System.out.println("Registering room commands...");
        RoomCommands.register();
        System.out.println("Registering room requests...");
        RoomRequests.register();
        System.out.println("ExamplePlugin loaded!");
        // sql resource "rooms"
        //    return new HashSet<>(Room.getRooms().values()).toString();
    }

    @Override
    protected void onEnable() {}

    @Override
    protected void onDisable() {}

    @Override
    public RoomPluginConfig getConfig() {
        return config;
    }
}