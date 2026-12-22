package com.twispan.create_encapsulated.mixins;

import com.cobblemon.mod.common.api.interaction.PokemonInteraction;
import com.cobblemon.mod.common.api.interaction.PokemonInteractions;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.twispan.create_encapsulated.extras.deployers.DeployerOwnerHolder;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PokemonEntity.class)
public class DeployerPokemonInteractionMixin {
    @WrapOperation(
            method = "attemptItemInteraction(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/cobblemon/mod/common/api/interaction/PokemonInteractions;findInteraction(Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;)Lcom/cobblemon/mod/common/api/interaction/PokemonInteraction;"))
    private PokemonInteraction create_encapsulated$deployerInteraction(PokemonInteractions instance,
                                                                       PokemonEntity pokemon,
                                                                       Operation<PokemonInteraction> original,
                                                                       @Local(argsOnly = true) Player player) {
        if ((player instanceof DeployerFakePlayer
                && player.getUUID().equals(pokemon.getOwnerUUID()))) {
            DeployerOwnerHolder.STAND_IN.set(player);
            try {
                return original.call(instance, pokemon);
            } finally {
                DeployerOwnerHolder.STAND_IN.remove();
            }
        }
        return original.call(instance, pokemon);
    }
}
