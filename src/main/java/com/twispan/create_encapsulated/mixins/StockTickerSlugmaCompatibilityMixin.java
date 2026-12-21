package com.twispan.create_encapsulated.mixins;

import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.twispan.create_encapsulated.registries.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(StockTickerBlockEntity.class)
public class StockTickerSlugmaCompatibilityMixin {
    @Inject(method = "isKeeperPresent", at = @At("HEAD"), cancellable = true)
    private void createEncapsulated$acceptSlugmaBurner(CallbackInfoReturnable<Boolean> cir) {
        StockTickerBlockEntity ticker = (StockTickerBlockEntity) (Object) this;
        Level level = ticker.getLevel();
        if (level == null) return;

        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos pos = ticker.getBlockPos().relative(side);
            if (level.getBlockState(pos).is(ModBlocks.SLUGMA_BURNER.get())) {
                cir.setReturnValue(true);
                return;
            }
        }
    }
}
