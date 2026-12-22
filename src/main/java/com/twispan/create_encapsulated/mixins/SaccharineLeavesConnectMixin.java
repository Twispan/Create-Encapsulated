package com.twispan.create_encapsulated.mixins;

import com.cobblemon.mod.common.CobblemonBlocks;
import com.simibubi.create.content.fluids.pipes.VanillaFluidTargets;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VanillaFluidTargets.class)
public class SaccharineLeavesConnectMixin {
    @Inject(method = "canProvideFluidWithoutCapability", at = @At("HEAD"), cancellable = true)
    private static void create_encapsulated$saccharineProvidesFluidCapability(BlockState state,
                                                                              CallbackInfoReturnable<Boolean> cir) {
        if (state.is(CobblemonBlocks.SACCHARINE_LEAVES)) {
            cir.setReturnValue(true);
        }
    }
}
