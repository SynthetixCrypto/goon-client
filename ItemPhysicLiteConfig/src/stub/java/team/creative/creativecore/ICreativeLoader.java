package team.creative.creativecore;

import java.util.function.Consumer;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import team.creative.creativecore.client.ClientLoader;

public interface ICreativeLoader {
    void registerClient(ClientLoader loader);

    void registerClientRenderGui(Consumer<?> consumer);

    float getFluidViscosityMultiplier(Fluid fluid, Level level);
}
