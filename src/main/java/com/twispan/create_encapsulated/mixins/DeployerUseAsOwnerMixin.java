package com.twispan.create_encapsulated.mixins;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.twispan.create_encapsulated.compat.deployers.DeployerOwnerHolder;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Pokemon.class)
public class DeployerUseAsOwnerMixin {
    @Inject(
            method = "getOwnerEntity",
            at = @At("HEAD"),
            cancellable = true
    )
    private void create_encapsulated$useDeployerAsOwner(CallbackInfoReturnable<LivingEntity> cir) {
        LivingEntity player = DeployerOwnerHolder.STAND_IN.get();
        Pokemon pokemon = (Pokemon) (Object) this;
        if (player == null) return;
        if (!player.getUUID().equals(pokemon.getOwnerUUID())) return;
        cir.setReturnValue(player);
    }
}
