package tomeko.chatblock.commands

//? if forge {
/*import cc.polyfrost.oneconfig.utils.commands.CommandManager
import cc.polyfrost.oneconfig.utils.commands.annotations.Command
import cc.polyfrost.oneconfig.utils.commands.annotations.Main
*///?} else {
//? if ornithe {
/*import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents
import org.goonclient.goonconfig.api.commands.v1.CommandManager.literal
import org.goonclient.goonconfig.internal.legacy.command.ClientCommandRegistrationCallback
*///?} else {
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
//?}
import org.goonclient.goonconfig.utils.v1.dsl.openUI
//?}
import tomeko.chatblock.config.ChatBlockConfig
import tomeko.chatblock.utils.Constants

//? if forge {
//@Command(value = Constants.MOD_ID)
//?}
object ChatBlockCommand {
    //? if !forge {
    private var shouldOpenConfig: Boolean = false
    //?}

    fun register() {
        //? if forge {
        //CommandManager.INSTANCE.registerCommand(this)
        //?} else {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                literal(Constants.MOD_ID)
                    .executes { _ ->
                        shouldOpenConfig = true
                        1
                    }
            )
        }

        //? if ornithe {
        //MinecraftClientEvents.TICK_END.register { _ ->
        //?} else {
        ClientTickEvents.END_CLIENT_TICK.register { _ ->
            //?}
            if (!shouldOpenConfig) return@register

            ChatBlockConfig.openUI()

            shouldOpenConfig = false
        }
        //?}
    }

    //? if forge {
    /*@Main
    fun handle() {
        ChatBlockConfig.openGui()
    }
    *///?}
}