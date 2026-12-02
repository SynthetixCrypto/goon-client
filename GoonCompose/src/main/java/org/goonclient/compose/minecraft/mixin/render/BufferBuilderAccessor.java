package org.goonclient.compose.minecraft.mixin.render;

//? if >= 1.21.11 {
import com.mojang.blaze3d.vertex.BufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BufferBuilder.class)
public interface BufferBuilderAccessor {
    @Accessor("vertexPointer")
    long gooncompose$getVertexPointer();

    @Accessor("vertices")
    int gooncompose$getVertices();

    @Accessor("vertexSize")
    int gooncompose$getVertexSize();

    @Accessor("elementsToFill")
    int gooncompose$getElementsToFill();
}
//?}
