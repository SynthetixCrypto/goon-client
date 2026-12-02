package org.goonclient.example.command;

import org.goonclient.example.ExampleMod;
import cc.polyfrost.oneconfig.utils.commands.annotations.Command;
import cc.polyfrost.oneconfig.utils.commands.annotations.Main;

/**
 * An example command implementing the Command api of GoonConfig.
 * Registered in ExampleMod.java with `CommandManager.INSTANCE.registerCommand(new ExampleCommand());`
 *
 * @see Command
 * @see Main
 * @see ExampleMod
 */
@Command(value = ExampleMod.MODID, description = "Access the " + ExampleMod.NAME + " GUI.")
public class ExampleCommand {
    @Main
    private void handle() {
        ExampleMod.INSTANCE.config.openGui();
    }
}