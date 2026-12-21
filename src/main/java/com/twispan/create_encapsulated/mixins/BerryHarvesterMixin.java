package com.twispan.create_encapsulated.mixins;

import com.cobblemon.mod.common.CobblemonSounds;
import com.cobblemon.mod.common.block.BerryBlock;
import com.cobblemon.mod.common.block.entity.BerryBlockEntity;
import com.simibubi.create.AllTags;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

@Mixin(HarvesterMovementBehaviour.class)
public class BerryHarvesterMixin {
    @Inject(method = "visitNewPosition", at = @At("HEAD"), cancellable = true)
    private void create_encapsulated$harvestBerry(MovementContext context, BlockPos pos, CallbackInfo callbackInfo) {
        Level world = context.world;
        if (world.isClientSide) return;

        BlockState stateVisited = world.getBlockState(pos);
        if (stateVisited.isAir() || AllTags.AllBlockTags.NON_HARVESTABLE.matches(stateVisited))
            return;

        if (!(stateVisited.getBlock() instanceof BerryBlock)) return;
        callbackInfo.cancel();

        if (stateVisited.getValue(BerryBlock.Companion.getAGE()) != BerryBlock.FRUIT_AGE) return;

        if (!(world.getBlockEntity(pos) instanceof BerryBlockEntity berryBlockEntity)) return;

        Collection<ItemStack> drops = berryBlockEntity.harvest(world, stateVisited, pos);
        world.playSound(null, pos, CobblemonSounds.BERRY_HARVEST, SoundSource.BLOCKS, 1F, 1F);
        MovementBehaviour behaviour = (MovementBehaviour) this;
        for (ItemStack stack : drops) {
            behaviour.collectOrDropItem(context, stack);
        }
    }
}
