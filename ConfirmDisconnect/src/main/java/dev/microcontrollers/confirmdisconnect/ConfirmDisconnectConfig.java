package dev.microcontrollers.confirmdisconnect;

import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.annotations.Switch;

public class ConfirmDisconnectConfig extends Config {

    public static final ConfirmDisconnectConfig INSTANCE = new ConfirmDisconnectConfig();
    @Switch(title = "Main Toggle")
    public boolean mainToggle = false;

    public ConfirmDisconnectConfig() {
        super("confirm_disconnect.json", "Confirm Disconnect", Category.OTHER);

        loadFrom("patcher.toml");
    }
}
