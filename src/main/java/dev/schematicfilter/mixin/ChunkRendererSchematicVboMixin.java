package dev.schematicfilter.mixin;

import fi.dy.masa.litematica.render.schematic.block.BlockModelRendererSchematic;
import fi.dy.masa.litematica.render.schematic.block.FluidModelRendererSchematic;
import fi.dy.masa.litematica.render.schematic.block.IBlockOutputSchematic;
import net.minecraft.world.phys.Vec3;
import dev.schematicfilter.SchematicBlockFilter;
import fi.dy.masa.litematica.render.schematic.cache.ChunkCacheSchematic;
import fi.dy.masa.litematica.render.schematic.ChunkMeshDataSchematic;
import fi.dy.masa.litematica.render.schematic.ChunkRenderDataSchematic;
import fi.dy.masa.litematica.render.schematic.ChunkRenderDispatcherBufferPack;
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
        BlockModelRendererSchematic blocks, FluidModelRendererSchematic fluids, BlockPos pos,
        ChunkRenderDataSchematic data, ChunkMeshDataSchematic mesh, ChunkRenderDispatcherBufferPack buffers,
        IBlockOutputSchematic output, Vec3 camera, VisGraph visibility, CallbackInfo ci
    ) {
        if (SchematicBlockFilter.isFiltering() && !SchematicBlockFilter.visible(pos, schematicWorldView.getBlockState(pos).getBlock())) {
            ci.cancel();
        }
    }
}
