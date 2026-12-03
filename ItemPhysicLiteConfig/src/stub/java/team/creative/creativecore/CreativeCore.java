package team.creative.creativecore;

import java.util.function.Consumer;

//? if <1.21.4 {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
*///?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import team.creative.creativecore.client.ClientLoader;

public class CreativeCore {
    private static final ICreativeLoader LOADER = new ICreativeLoader() {

        @Override
        public void registerClient(ClientLoader loader) {}

        @Override
        public void registerClientRenderGui(Consumer<?> consumer) {
            //? if <1.21.4
            //HudRenderCallback.EVENT.register((graphics, tickCounter) -> ((Consumer<Object>) consumer).accept(graphics));
        }

        @Override
        public float getFluidViscosityMultiplier(Fluid fluid, Level level) {
            return fluid.getTickDelay(level) / 5.0F;
        }
    };

    public static ICreativeLoader loader() {
        return LOADER;
    }
}
