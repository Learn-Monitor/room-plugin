package de.igslandstuhl.rooms;

import de.igslandstuhl.database.plugins.config.BoolSetting;
import de.igslandstuhl.database.plugins.config.PluginConfig;
import de.igslandstuhl.database.plugins.config.PluginSetting;

public class RoomPluginConfig extends PluginConfig<RoomPlugin> {
    private final BoolSetting exampleSetting;

    private RoomPluginConfig(RoomPlugin plugin, BoolSetting exampleSetting) {
        super(plugin, new PluginSetting[] {exampleSetting});
        this.exampleSetting = exampleSetting;
    }
    RoomPluginConfig(RoomPlugin plugin) {
        this(plugin,
            new BoolSetting("example", "Example Setting", "Does nothing", false)
        );
    }

    public boolean isExample() {
        return exampleSetting.isEnabled();
    }
}
