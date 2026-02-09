package com.AnonDex.MessagingUI;

import com.AnonDex.MessagingUI.MsgUI.MsgCommand;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

public class MessagingUIPlugin extends JavaPlugin {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public MessagingUIPlugin(JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("Enabled Plugin %s version %s", this.getName(), this.getManifest().getVersion().toString());
    }

    @Override
    protected void setup() {
        this.getCommandRegistry().registerCommand(new MsgCommand());
    }
}
