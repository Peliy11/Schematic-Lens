package dev.schematicfilter.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.schematicfilter.SchematicBlockFilter;
import fi.dy.masa.litematica.render.schematic.ChunkCacheSchematic;
import fi.dy.masa.litematica.render.schematic.ChunkMeshDataSchematic;
import fi.dy.masa.litematica.render.schematic.ChunkRenderDataSchematic;
import fi.dy.masa.litematica.render.schematic.ChunkRenderDispatcherBuffers;
import fi.dy.masa.litematica.render.schematic.ChunkRendererSchematicVbo;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.core.BlockPos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(value = ChunkRendererSchematicVbo.class, remap = false)
abstract class ChunkRendererSchematicVboMixin {
    @Shadow protected ChunkCacheSchematic schematicWorldView;

    @Inject(method = "renderBlocksAndOverlay", at = @At("HEAD"),
        cancellable = true, require = 1)
    private void schematicFilter$skipHiddenBlock(
        BlockPos pos, ChunkRenderDataSchematic data, ChunkMeshDataSchematic mesh,
        ChunkRenderDispatcherBuffers buffers, Set<?> blockLayers, Set<?> renderLayers,
        PoseStack matrices, VisGraph visibility, CallbackInfo ci
    ) {
        if (SchematicBlockFilter.isFiltering() && !SchematicBlockFilter.visible(pos, schematicWorldView.getBlockState(pos).getBlock())) {
            ci.cancel();
        }
    }
}
