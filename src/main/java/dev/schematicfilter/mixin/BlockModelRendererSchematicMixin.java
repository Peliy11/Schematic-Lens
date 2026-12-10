package dev.schematicfilter.mixin;

import dev.schematicfilter.SchematicBlockFilter;
import fi.dy.masa.litematica.render.schematic.block.BlockModelRendererSchematic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.BlockAndTintGetter;

import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;



@Mixin(value = BlockModelRendererSchematic.class, remap = false)
abstract class BlockModelRendererSchematicMixin {
    @Inject(method = "shouldRenderModelSide", at = @At("HEAD"),
        cancellable = true, require = 1)
    private void schematicFilter$showFaceNextToHiddenBlock(
        BlockAndTintGetter world, BlockState state, BlockPos pos, Direction side,
        BlockPos neighborPos, CallbackInfoReturnable<Boolean> cir
    ) {
        if (SchematicBlockFilter.isFiltering() && !SchematicBlockFilter.visible(neighborPos, world.getBlockState(neighborPos).getBlock())) {
            cir.setReturnValue(true);
        }
    }
}
