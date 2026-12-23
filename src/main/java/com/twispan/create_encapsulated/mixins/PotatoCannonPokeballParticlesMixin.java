package com.twispan.create_encapsulated.mixins;

import com.cobblemon.mod.common.item.PokeBallItem;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonRenderHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PotatoCannonRenderHandler.class)
public class PotatoCannonPokeballParticlesMixin {
    @Shadow private float nextPitch;

    @Inject(method = "beforeShoot", at = @At("HEAD"), cancellable = true)
    private void createEncapsulated$pokeballParticles(float nextPitch, Vec3 location,
                                                      Vec3 motion, ItemStack stack, CallbackInfo ci) {
        if (!(stack.getItem() instanceof PokeBallItem)) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        this.nextPitch = nextPitch;

        Vec3 vel = motion.scale(0.2);
        for (int i = 0; i < 3; i++) {
            level.addParticle(ParticleTypes.CLOUD, location.x, location.y, location.z,
                    vel.x + (level.random.nextDouble() - 0.5) * 0.2,
                    vel.y + (level.random.nextDouble() - 0.5) * 0.2,
                    vel.z + (level.random.nextDouble() - 0.5) * 0.2);
        }
        ci.cancel();
    }
}
