package tomeko.chatblock.config

//? if forge {
/*import cc.polyfrost.oneconfig.config.Config
import cc.polyfrost.oneconfig.config.annotations.*
import cc.polyfrost.oneconfig.config.core.ConfigUtils
import cc.polyfrost.oneconfig.config.data.*
import cc.polyfrost.oneconfig.config.elements.*
import java.lang.reflect.Field
*///?} else {
import org.goonclient.goonconfig.api.config.v1.Config
import org.goonclient.goonconfig.api.config.v1.annotations.*
//?}
import tomeko.chatblock.utils.Constants

object ChatBlockConfig : Config(
    //? if forge {
    /*Mod(
        Constants.MOD_NAME,
        ModType.UTIL_QOL,
        "/assets/${Constants.MOD_ID}/icon.png"
    ),
    "${Constants.MOD_ID}.json"
    *///?} else {
    "${Constants.MOD_ID}.json",
    "/assets/${Constants.MOD_ID}/icon.png",
    Constants.MOD_NAME,
    Category.UTILITY
    //?}
) {
    fun register() {
        //? if forge {
        //initialize()
        //?} else {
        preload()
        //?}
    }

    //? if !forge {
    @MasterToggle
    var enabled: Boolean = true
    //?}

    //? if forge {
    //@Exclude
    //?}
    const val CATEGORY_BLOCK_RECEIVING = "Block Receiving Custom Messages"

    @Switch(
        //? if forge {
        //name
            //?} else {
            title
                //?}
        = "Case-sensitive",
        category = CATEGORY_BLOCK_RECEIVING
    )
    var blockReceivingCaseSensitive: Boolean = false

    @Switch(
        //? if forge {
        //name
            //?} else {
            title
                //?}
        = "Send message informing about a block",
        category = CATEGORY_BLOCK_RECEIVING
    )
    var blockReceivingInfoMessage: Boolean = false

    //? if !forge {
    @StringList(
        title = "Block receiving following messages:",
        description = "Block messages below from appearing in the chat (supports Java/Kotlin regex)",
        category = CATEGORY_BLOCK_RECEIVING
    )
    var messagesToBlockReceivingStringList: String = ""
    //?}

    //? if forge {
    //@CustomOption(id = "blockReceiving")
    //?}
    var messagesToBlockReceiving: Array<String> = emptyArray()
    //? if !forge {
    get() = messagesToBlockReceivingStringList.split("\n").filter { it.isNotBlank() }.toTypedArray()
//?}


    //? if forge {
    //@Exclude
    //?}
    const val CATEGORY_BLOCK_SENDING = "Block Sending Custom Words"

    @Slider(
        //? if forge {
        //name
            //?} else {
            title
                //?}
        = "Similarity",
        min = 1f,
        max = 100f,
        step =
            //? if forge {
            //1
        //?} else {
        1f
    //?}
        , category = CATEGORY_BLOCK_SENDING
    )
    var blockSendingSimilarity: Int = 100

    @Switch(
        //? if forge {
        //name
            //?} else {
            title
                //?}
        = "Send message informing about a block",
        category = CATEGORY_BLOCK_SENDING
    )
    var blockSendingInfoMessage: Boolean = true

    //? if !forge {
    @StringList(
        title = "Block sending following words:",
        description = "Block words below from being sent by yourself in chat",
        category = CATEGORY_BLOCK_SENDING
    )
    var wordsToBlockSendingStringList: String = ""
    //?}

    //? if forge {
    //@CustomOption(id = "blockSending")
    //?}
    var wordsToBlockSending: Array<String> = emptyArray()
    //? if !forge {
    get() = wordsToBlockSendingStringList.split(" ").filter { it.isNotBlank() }.toTypedArray()
    //?}


    //? if forge {
    //@Exclude
    //?}
    const val CATEGORY_DEBUG = "Debug"

    @Switch(
        //? if forge {
        //name
            //?} else {
            title
                //?}
        = "Debug Mode",
        category = CATEGORY_DEBUG
    )
    var debugModeEnabled = false

    //? if forge {
    /*override fun getCustomOption(
        field: Field,
        annotation: CustomOption,
        page: OptionPage,
        mod: Mod,
        migrate: Boolean
    ): BasicOption {
        when (annotation.id) {
            "blockReceiving" -> {
                val option = BlockReceivingListOption
                ConfigUtils.getSubCategory(page, CATEGORY_BLOCK_RECEIVING, "").options.add(option)
                return option
            }

            else -> {
                val option = BlockSendingListOption
                ConfigUtils.getSubCategory(page, CATEGORY_BLOCK_SENDING, "").options.add(option)
                return option
            }
        }
    }

    override fun load() {
        super.load()

        BlockReceivingListOption.apply {
            items.clear()
            items.addAll(messagesToBlockReceiving.map { message ->
                WrappedBlock(
                    message = message,
                    onRemove = { willBeRemoved = it },
                    splitOnSpace = false,
                    owner = BlockReceivingListOption
                )
            })
        }

        BlockSendingListOption.apply {
            items.clear()
            items.addAll(wordsToBlockSending.map { message ->
                WrappedBlock(
                    message = message,
                    onRemove = { willBeRemoved = it },
                    splitOnSpace = true,
                    owner = BlockSendingListOption
                )
            })
        }
    }

    override fun save() {
        messagesToBlockReceiving = BlockReceivingListOption.items
            .map { it.message }
            .toTypedArray()

        wordsToBlockSending = BlockSendingListOption.items
            .flatMap { it.message.split(Regex("\\s+")) }
            .filter { it.isNotBlank() }
            .toTypedArray()

        super.save()
    }
    *///?}
}