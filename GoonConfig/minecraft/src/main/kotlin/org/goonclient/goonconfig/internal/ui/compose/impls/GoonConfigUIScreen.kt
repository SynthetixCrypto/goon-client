package org.goonclient.goonconfig.internal.ui.compose.impls

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.platform.FrameRecomposer
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.PlatformContext
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.scene.CanvasLayersComposeScene
import androidx.compose.ui.scene.ComposeScene
import androidx.compose.ui.scene.SingleComposeSceneRenderingScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import com.mojang.blaze3d.platform.InputConstants
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.CoroutineContext
import kotlin.math.pow
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import org.goonclient.compose.backend.GoonCanvas
import org.goonclient.compose.backend.GoonCompose
import org.goonclient.compose.host.LocalComposeOptions
import org.goonclient.compose.minecraft.mc.McItemIcons
import org.goonclient.compose.render.GoonBitmap
import org.goonclient.compose.render.GoonGlyphPage
import org.goonclient.compose.render.GoonRenderer
import org.goonclient.compose.render.GoonTessellator
import org.goonclient.goonconfig.api.config.v1.ConfigManager
import org.goonclient.goonconfig.api.config.v1.Tree
import org.goonclient.goonconfig.api.hud.v1.HudManager
import org.goonclient.goonconfig.api.platform.v1.Platform
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.components.releaseFeedback
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindManager
import org.goonclient.goonconfig.api.ui.v1.keybind.GoonConfigKeybind
import org.goonclient.goonconfig.api.ui.v1.platform.GoonConfigComposeOptions
import org.goonclient.goonconfig.internal.ClassPreloader
import org.goonclient.goonconfig.internal.MainMenuFpsSampler
import org.goonclient.goonconfig.internal.GoonConfig
import org.goonclient.goonconfig.internal.GoonConfigConfig
import org.goonclient.goonconfig.internal.ThemeConfig
import org.goonclient.goonconfig.internal.ui.GoonConfigInterface
import org.goonclient.goonconfig.internal.ui.UiErrors
import org.goonclient.goonconfig.internal.ui.api.ConfigRegistry
import org.goonclient.goonconfig.internal.ui.api.ConfigSource
import org.goonclient.goonconfig.internal.ui.api.HotwireBridge
import org.goonclient.goonconfig.internal.ui.components.AnimationsMotionScale
import org.goonclient.goonconfig.internal.ui.components.warmIconCache
import org.goonclient.compose.minecraft.screen.ComposeScreen
import org.goonclient.compose.minecraft.screen.ComposeSupport
import org.goonclient.compose.minecraft.screen.sceneDensity
import org.goonclient.goonconfig.internal.ui.compose.GoonConfigComposeHooks
import org.goonclient.goonconfig.internal.ui.guiCloseAnimationMillis
import org.goonclient.goonconfig.internal.ui.hud.LegacyHudRenderer
import org.goonclient.goonconfig.internal.ui.hud.screens.HudEditorViewport
import org.goonclient.goonconfig.internal.ui.keybind.KeybindRecordingBus
import org.goonclient.goonconfig.internal.ui.navigation.graph.KeybindsGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.ModConfigRoute
import org.goonclient.goonconfig.internal.ui.navigation.graph.HomeGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.PreferencesGraph
import org.goonclient.goonconfig.internal.ui.navigation.graph.ThemesGraph
import org.goonclient.goonconfig.internal.ui.shell.HudEditorRoute
import org.goonclient.goonconfig.internal.ui.shell.SearchFocus
import org.goonclient.goonconfig.internal.ui.shell.ShellController
import org.goonclient.goonconfig.internal.ui.sound.UiSoundEvent
import org.goonclient.goonconfig.internal.ui.sound.UiSounds
import org.goonclient.goonconfig.internal.ui.themes.updateAccent
import org.goonclient.goonconfig.utils.v1.Multithreading

//? if > 1.8.9 {
import net.minecraft.client.gui.GuiGraphicsExtractor
//?}

//? if < 1.21.11 && > 1.8.9 {
/*import org.lwjgl.glfw.GLFW
*///?}

class GoonConfigUIScreen @JvmOverloads constructor(
    private val initialTreeId: String? = null,
    private val initialCategory: String? = null,
    private val initialTree: Tree? = null,
) : ComposeScreen(options = GoonConfigComposeOptions) {
    private var initialRoute: Any? = null

    override val retainsScene: Boolean get() = this === sharedScreen

    // over the blur, legacy HUDs stay as sharp as the HUD previews next to them
    override val underlay get() = LegacyHudRenderer.liveDraw.takeIf { client.level != null }

    override fun blurAlpha(): Float {
        if (!ThemeConfig.enableBackgroundBlur || ThemeConfig.reduceTransparency) return 0f
        if (!ThemeConfig.animations) return if (closeRequested) 0f else 1f
        val now = System.currentTimeMillis()
        val progress = if (closeRequested) {
            if (closeAnimationMs <= 0L) 0f
            else 1f - easeOutExpo((now - closeRequestedAt).toFloat() / closeAnimationMs)
        } else {
            (now - openedAt).toFloat() / OPEN_ANIMATION_MS
        }
        return progress.coerceIn(0f, 1f)
    }

    companion object {
        private val LOGGER = LogManager.getLogger("Goon Config/UI")

        private val shell: ShellController = ShellController.shared

        private var sharedScreen: GoonConfigUIScreen? = null

        private fun shared(): GoonConfigUIScreen =
            sharedScreen ?: run { ClassPreloader.recordFirstOpen(); dropPrerasteredLater(); GoonConfigUIScreen() }.also { sharedScreen = it }

        @JvmStatic
        fun forRoute(route: Any?): GoonConfigUIScreen = shared().also {
            it.initialRoute = route
            it.resumeNext = false
            it.minimalNext = false
        }

        /** Opens as a search bar only, which expands into the full menu once a result navigates */
        @JvmStatic
        fun minimal(): GoonConfigUIScreen = forRoute(HomeGraph).also { it.minimalNext = true }

        @JvmStatic
        fun open(): GoonConfigUIScreen = forRoute(null)

        /** For returning from a HUD editor opened from the GoonConfig menu */
        @JvmStatic
        fun resume(): GoonConfigUIScreen =
            if (shell.layout.minimal) minimal() else forRoute(null).also { it.resumeNext = true }

        private const val OPEN_ANIMATION_MS = 250L

        /** Serialized so two closes in quick succession cannot write the same files at once */
        private val SAVE_EXECUTOR = Executors.newSingleThreadExecutor { r ->
            Thread(r, "Goon Config-ConfigSave").apply { isDaemon = true }
        }

        private val savePending = AtomicBoolean(false)

        internal fun scheduleSave() {
            if (!savePending.compareAndSet(false, true)) return
            SAVE_EXECUTOR.execute {
                savePending.set(false)
                try {
                    ConfigManager.active().saveAll()
                } catch (t: Throwable) {
                    LOGGER.error("Failed to save configs on Goon Config UI close", t)
                }
            }
        }

        /** [restored] marks a route that puts the user back where they were rather than opening a fixed page */
        private data class OpeningRoute(val route: Any, val restored: Boolean = false)

        private fun resolveOpeningRoute(): OpeningRoute {
            val route = shell.navigation.lastRoute
            // "Reopen HUD editor" is off by default so the editor is never restored as a page
            if (route == null || !GoonConfigConfig.remembersPageClosedAt(shell.session.lastClosedAt) ||
                (route === HudEditorRoute && !GoonConfigConfig.restoreHudEditor)) return OpeningRoute(HomeGraph)
            return OpeningRoute(route, restored = true)
        }

        private const val WARM_FRAMES = 6

        private const val PRERASTER_DROP_DELAY_S = 5L

        private var warm: WarmScene? = null

        @Volatile
        private var warmStopped = false

        private var warmNanos = 0L

        private var warmDeferred = false

        @JvmStatic
        fun warmBusy(): Boolean = !warmStopped && !warmDeferred

        @JvmStatic
        fun warmStep(allowed: Boolean): Boolean {
            warmDeferred = !warmStopped && !allowed
            if (warmDeferred) {
                warm?.close()
                warm = null
                warmNanos = 0L
                return false
            }
            if (!warmStopped && MainMenuFpsSampler.isAnySampling()) return false
            if (!warmStopped) {
                val start = System.nanoTime()
                val more = try {
                    warm?.let { it.frame(); it.frames < WARM_FRAMES } ?: (createWarmScene()?.also { warm = it } != null)
                } catch (t: Throwable) {
                    LOGGER.warn("Failed to warm the Goon Config UI after {} frames; it will start cold", warm?.frames ?: 0, t)
                    false
                }
                warmNanos += System.nanoTime() - start
                if (more) return false
                warm?.takeIf { it.frames >= WARM_FRAMES }?.let {
                    LOGGER.info("Warmed the Goon Config UI ({} frames) in {}ms", it.frames, warmNanos / 1_000_000L)
                }
            }
            warmStopped = true
            warm?.close()
            warm = null
            return true
        }

        @JvmStatic
        fun stopWarmUp() {
            warmStopped = true
        }

        private fun dropPrerasteredLater() {
            Multithreading.schedule({
                LOGGER.info("Dropped {} unused prerasterized glyphs", GoonGlyphPage.dropPrerastered())
            }, PRERASTER_DROP_DELAY_S, TimeUnit.SECONDS)
        }

        private fun createWarmScene(): WarmScene? {
            if (java.lang.Boolean.getBoolean("goonconfig.debug.noWarmCompose") || sharedScreen != null || !ComposeSupport.isAvailable) return null
            val w = Platform.screen().windowWidth()
            val h = Platform.screen().windowHeight()
            if (w <= 0 || h <= 0) return null
            return WarmScene(w, h, sceneDensity(), Platform.screen().viewportWidth().toFloat() / w)
        }

        @JvmStatic
        fun openLastSession() {
            if (resolveOpeningRoute().route === HudEditorRoute) HudManager.openEditor()
            else Platform.screen().display(open())
        }
    }

    @Volatile private var closeRequested = false
    @Volatile private var closeRequestedAt = 0L
    @Volatile private var closeAnimationMs = 0L
    @Volatile private var openedAt = 0L

    private fun beginClose() {
        if (closeRequested) return
        closeRequested = true
        closeRequestedAt = System.currentTimeMillis()
        closeAnimationMs = guiCloseAnimationMillis()
        UiSounds.play(UiSoundEvent.CLOSE)
        UiSounds.releaseAmbience()
    }

    private fun cancelClose(): Boolean {
        if (!closeRequested) return false

        // Resume the opening blur animation from current blur intensity
        val now = System.currentTimeMillis()
        val blurProgress = if (closeAnimationMs <= 0L) 0f
            else 1f - easeOutExpo((now - closeRequestedAt).toFloat() / closeAnimationMs)
        openedAt = now - (blurProgress.coerceIn(0f, 1f) * OPEN_ANIMATION_MS).toLong()

        closeRequested = false
        requestOpenCallback?.invoke()
        UiSounds.play(UiSoundEvent.OPEN)
        UiSounds.acquireAmbience()
        return true
    }

    /** The page this screen is showing which survives the scene being disposed and rebuilt */
    private var route: Any? by mutableStateOf(null)

    /** True when [route] is a page being put back rather than a page being opened */
    private var restoring by mutableStateOf(false)

    private var resumeNext = false

    private var minimalNext = false

    private var openRevision by mutableIntStateOf(0)

    @Volatile private var everOpened = false

    private fun markClosed() {
        shell.session.markClosed(System.currentTimeMillis())
    }

    override fun init() {
        stopWarmUp()
        GoonConfig.dismissFirstLaunchToast()
        updateAccent()
        ConfigRegistry.loadFrom(ConfigManager.active(), ConfigSource.OC)
        initialTree?.let { ConfigRegistry.registerTree(it, ConfigSource.OC) }
        // what Hotwire's own screen changed, such as an update it queued for the next launch, tells the Hotwire pages nothing
        HotwireBridge.invalidate()

        val isResume = resumeNext
        resumeNext = false
        shell.layout.updateMinimal(minimalNext)
        minimalNext = false
        val (target, targetRestoring) = when {
            isResume -> (shell.navigation.lastRoute?.takeIf { it !== HudEditorRoute } ?: HomeGraph) to true
            initialRoute != null -> initialRoute to false
            initialTreeId != null -> ModConfigRoute(initialTreeId, initialCategory) to false
            else -> {
                val opening = resolveOpeningRoute()
                val resolved = opening.route.takeIf { it !== HudEditorRoute } ?: HomeGraph
                resolved to (opening.restored && resolved === opening.route)
            }
        }
        route = target
        restoring = targetRestoring
        openRevision++
        if (!shell.layout.minimal) shell.navigation.recordLastRoute(target)

        try {
            shell.session.updatePlayerName(Minecraft.getInstance().user.name)
        } catch (t: Throwable) {
            UiErrors.warn("Failed to read the player name for the Goon Config UI", t)
            shell.session.updatePlayerName("Player")
        }
        val keepFocus = if (shell.search.fieldFocused) SearchFocus.Focus else SearchFocus.Unfocus
        shell.search.requestFocus(when {
            shell.layout.minimal -> SearchFocus.SelectAll
            isResume -> keepFocus
            GoonConfigConfig.instantSearch -> SearchFocus.SelectAll
            targetRestoring -> keepFocus
            else -> SearchFocus.Unfocus
        })
        try {
            val loaderStr = Platform.loader().loaderString
            val parts = loaderStr.split("-", limit = 2)
            if (parts.size == 2) {
                shell.session.updateVersionLabel("${parts[1].replaceFirstChar { it.uppercase() }} ${parts[0]}")
            } else {
                shell.session.updateVersionLabel(loaderStr)
            }
        } catch (t: Throwable) {
            UiErrors.warn("Failed to build the version label for the Goon Config UI", t)
            shell.session.updateVersionLabel("Goon Config")
        }

        HudManager.overrideShowInScreens = true
        HudManager.isConfigUiOpen = true

        closeRequested = false
        closeRequestedAt = 0L
        closeAnimationMs = 0L

        everOpened = true
        openedAt = System.currentTimeMillis()
        UiSounds.play(UiSoundEvent.OPEN)
        UiSounds.acquireAmbience()
        shell.session.resume()
        super.init()
        requestOpenCallback?.invoke()
    }

    /**
     * A scene that failed mid-frame is thrown away and rebuilt while the menu stays open so the
     * rebuild is treated as coming back from another screen which stops the GUI hanging
     */
    override fun onSceneRebuilding() {
        shell.navigation.lastRoute?.takeIf { it !== HudEditorRoute }?.let { route = it }
        restoring = true
        if (shell.search.fieldFocused) shell.search.requestFocus(SearchFocus.Focus)
    }

    override fun removed() {
        HudManager.overrideShowInScreens = false
        HudManager.isConfigUiOpen = false
        shell.layout.updateShellBounds(null)
        shell.session.stop()
        UiSounds.releaseAmbience()
        // writing every registered tree hitches and Minecraft only re-grabs the cursor once this returns
        scheduleSave()
        super.removed()
    }

    override fun isPauseScreen(): Boolean = GoonConfigConfig.pauseGame

    private fun handleGoonConfigKeybind(onRelease: Boolean = false): Boolean {
        if (closeRequested) return cancelClose()
        // the minimal menu's footer advertises this keybind as opening the HUD editor
        if (shell.layout.minimal) {
            HudManager.openEditor()
            return true
        }
        if (GoonConfigConfig.keybindClosesGui) {
            if (!onRelease) GoonConfigConfig.notifyKeybindClosedGui()
            beginClose()
            requestCloseCallback?.invoke()
        } else {
            HudManager.openEditor()
        }
        return true
    }

    override fun handleKeyPressed(key: Int, modifiers: Int): Boolean {
        if (key == InputConstants.KEY_ESCAPE) {
            if (!closeRequested) {
                beginClose()
                requestCloseCallback?.invoke()
            }
            return true
        }
        val toggleKey = GoonConfigConfig.goonConfigKeybind.keyCodes?.firstOrNull()
        if (toggleKey != null && key == toggleKey && !KeybindRecordingBus.isRecording && !isModifierTapBind) {
            return handleGoonConfigKeybind()
        }
        return false
    }

    override val modifierTapKeys: Set<Int>? get() = GoonConfigComposeHooks.modifierTapKeys

    override fun handleModifierTapped() {
        handleGoonConfigKeybind(onRelease = true)
    }

    /** Mouse side buttons navigate the page history like a browser */
    override fun handleMouseClicked(button: Int): Boolean {
        if (KeybindRecordingBus.isRecording) return false
        // Only side and extra mouse buttons can trigger the GoonConfig keybind
        //~ if < 1.21.11 && > 1.8.9 'InputConstants.MOUSE_BUTTON_4' -> 'GLFW.GLFW_MOUSE_BUTTON_4'
        if (button >= InputConstants.MOUSE_BUTTON_4 &&
            KeybindManager.isTriggeredByMouse(GoonConfigConfig.goonConfigKeybind, button)
        ) {
            return handleGoonConfigKeybind()
        }
        if (!closeRequested && shell.navigation.isReady && !shell.layout.minimal) {
            when (button) {
                //~ if < 1.21.11 && > 1.8.9 'InputConstants.MOUSE_BUTTON_4' -> 'GLFW.GLFW_MOUSE_BUTTON_4'
                InputConstants.MOUSE_BUTTON_4 -> {
                    if (KeybindManager.hasTriggeredMouseBind(button)) return true
                    UiSounds.play(UiSoundEvent.CLICK)
                    shell.navigation.back()
                    return true
                }
                //~ if < 1.21.11 && > 1.8.9 'InputConstants.MOUSE_BUTTON_5' -> 'GLFW.GLFW_MOUSE_BUTTON_5'
                InputConstants.MOUSE_BUTTON_5 -> {
                    if (KeybindManager.hasTriggeredMouseBind(button)) return true
                    UiSounds.play(UiSoundEvent.CLICK)
                    shell.navigation.forward()
                    return true
                }
            }
        }
        return false
    }

    //? if > 1.8.9 {
    //~ if >= 26.1 'render' -> 'extractRenderState'
    override fun extractRenderState(ctx: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, tickDelta: Float) {
    //?} else {
    /*override fun render(mouseX: Int, mouseY: Int, tickDelta: Float) {
    *///?}
        // tcdcommons-based screens like Better Statistics Screen render their parent by hand each frame
        // and that would queue a fullscreen blur which smears over the popup so bail unless we are current
        if (Platform.screen().current<Any?>() !== this) return
        if (closeRequested && System.currentTimeMillis() - closeRequestedAt >= closeAnimationMs) {
            markClosed()
            //? if < 1.21.8 && > 1.8.9
            //renderBackground(ctx, mouseX, mouseY, tickDelta)
            Platform.screen().close()
            return
        }
        if (client.level == null) {
            HudManager.inWorld = false
            val sw = Platform.screen().guiWidth().toFloat()
            val sh = Platform.screen().guiHeight().toFloat()
            HudManager.guiScreenWidth = sw
            HudManager.guiScreenHeight = sh
            HudManager.prepare(sw, sh)
            McItemIcons.renderPending()
        }
        HudEditorViewport.update(Platform.screen().windowWidth(), Platform.screen().windowHeight())
        //? if > 1.8.9 {
        //~ if >= 26.1 'render' -> 'extractRenderState'
        super.extractRenderState(ctx, mouseX, mouseY, tickDelta)
        //?} else
        //super.render(mouseX, mouseY, tickDelta)
    }

    private fun easeOutExpo(progress: Float): Float {
        return if (progress >= 1f) 1f else 1f - 2f.pow(-10f * progress)
    }

    /** Holds a reference to the close-animation trigger from Compose */
    private var requestCloseCallback: (() -> Unit)? = null
    private var requestOpenCallback: (() -> Unit)? = null

    @Composable
    override fun compose() {
        val initialRoute = route ?: HomeGraph

        val containerSize = LocalWindowInfo.current.containerSize
        GoonConfigInterface(
            containerSize.width.toFloat(),
            containerSize.height.toFloat(),
            initialRoute = initialRoute,
            restoring = restoring,
            openRevision = openRevision,
            onCloseRequest = { beginClose() },
            onCloseReady = { closeRequest ->
                requestCloseCallback = closeRequest
            },
            onOpenReady = { openRequest ->
                requestOpenCallback = openRequest
            },
        ) { }
    }
}

@OptIn(InternalComposeUiApi::class)
private class WarmScene(w: Int, h: Int, density: Float, private val surface: Float) {
    private val queue = ConcurrentLinkedQueue<Runnable>()
    private val failure = AtomicReference<Throwable?>()
    private val scope = SingleComposeSceneRenderingScope {}
    private val shell = ShellController(warming = true)
    private val renderer = WarmRenderer()
    private val canvas = GoonCanvas(renderer)
    private var nanos = System.nanoTime()
    var frames = 0
        private set
    private val recomposer: FrameRecomposer
    private val scene: ComposeScene

    init {
        val thread = Thread.currentThread()
        val dispatcher = object : CoroutineDispatcher() {
            override fun isDispatchNeeded(context: CoroutineContext) = Thread.currentThread() !== thread
            override fun dispatch(context: CoroutineContext, block: Runnable) {
                queue += block
            }
        }
        GoonCompose.install()
        recomposer = FrameRecomposer(dispatcher + AnimationsMotionScale + CoroutineExceptionHandler { _, t -> failure.compareAndSet(null, t) }) {}
        scene = try {
            CanvasLayersComposeScene(
                frameRecomposer = recomposer,
                platformContext = WarmPlatformContext(IntSize(w, h)),
                invalidateLayout = scope::onSceneInvalidation,
                invalidateDraw = scope::onSceneInvalidation,
            )
        } catch (t: Throwable) {
            recomposer.close()
            throw t
        }
        try {
            scene.density = Density(density)
            scene.size = IntSize(w, h)
            shell.session.resume()
            if (GoonConfigConfig.instantSearch) shell.search.requestFocus(SearchFocus.SelectAll)
            scene.setContent {
                CompositionLocalProvider(LocalComposeOptions provides GoonConfigComposeOptions) {
                    GoonConfigComposeOptions.Decorate(this@WarmScene) { GoonConfigInterface(w.toFloat(), h.toFloat(), shell = shell) }
                }
            }
        } catch (t: Throwable) {
            close()
            throw t
        }
    }

    fun frame() {
        drain()
        recomposer.performFrame(nanos)
        scene.measureAndLayout()
        scene.sendPointerEvent(PointerEventType.Move, Offset(1f, 1f))
        renderer.save()
        renderer.scale(surface, surface)
        with(scope) { scene.render(recomposer, canvas, nanos) }
        renderer.restore()
        failure.get()?.let { throw it }
        nanos += 16_666_667L
        frames++
    }

    @OptIn(ExperimentalGoonConfigUiApi::class)
    fun close() {
        try {
            scene.close()
            recomposer.close()
            shell.session.stop()
            drain()
            releaseFeedback(this)
        } catch (t: Throwable) {
            LogManager.getLogger("Goon Config/UI").debug("Ignoring failure while closing the Goon Config UI warm-up scene", t)
        }
    }

    private fun drain() {
        while (true) (queue.poll() ?: return).run()
    }
}

@OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
private class WarmPlatformContext(size: IntSize) : PlatformContext by PlatformContext.Empty() {
    override val windowInfo: WindowInfo = object : WindowInfo {
        override val isWindowFocused: Boolean get() = true
        override val containerSize: IntSize = size
    }
}

private class WarmRenderer : GoonTessellator() {
    override val cpuOnly: Boolean get() = true

    override fun submit(texture: Any, premultiplied: Boolean, nearest: Boolean, verts: FloatArray, colors: IntArray, bounds: FloatArray) {}

    override fun bitmapTexture(bitmap: GoonBitmap): Any = bitmap

    override fun live(draw: (GoonRenderer) -> Unit) = draw(this)
}
