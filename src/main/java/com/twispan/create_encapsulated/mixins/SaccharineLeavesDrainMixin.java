package com.twispan.create_encapsulated.mixins;

import com.cobblemon.mod.common.CobblemonBlocks;
import com.simibubi.create.AllFluids;
import com.simibubi.create.content.fluids.pipes.VanillaFluidTargets;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.advancements.ModHooks;
import com.twispan.create_encapsulated.registries.ModGameRules;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_2;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;

@Mixin(VanillaFluidTargets.class)
public class SaccharineLeavesDrainMixin {
    @Inject(method = "drainBlock", at = @At("HEAD"), cancellable = true)
    private static void create_encapsulated$drainSaccharineLeaves(Level level, BlockPos pos, BlockState state,
                                                                  boolean simulate, CallbackInfoReturnable<FluidStack> cir) {
        if (!state.is(CobblemonBlocks.SACCHARINE_LEAVES) || state.getValue(WATERLOGGED)) return;

        int radius = Math.clamp(level.getGameRules().getInt(ModGameRules.HONEY_RADIUS), 1, 16);

        List<BlockPos> frontier = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();

        frontier.add(pos);
        visited.add(pos);

        while (!frontier.isEmpty()) {
            BlockPos current = frontier.removeFirst();
            BlockState currentState = level.getBlockState(current);
            if (currentState.getValue(AGE_2) == 2) {
                if (!simulate) {
                    level.setBlock(current, currentState.setValue(AGE_2, 0), Block.UPDATE_ALL);
                    ModHooks.onSaccharinePump(level, current);
                }
                cir.setReturnValue(new FluidStack(AllFluids.HONEY.get().getSource(), 250));
                return;
            }
            for (Direction dir : Direction.values()) {
                BlockPos neighbor = current.relative(dir);
                if (Math.abs(neighbor.getX() - pos.getX()) > radius) continue;
                if (Math.abs(neighbor.getY() - pos.getY()) > radius) continue;
                if (Math.abs(neighbor.getZ() - pos.getZ()) > radius) continue;

                if (visited.contains(neighbor)) continue;
                if (!level.getBlockState(neighbor).is(CobblemonBlocks.SACCHARINE_LEAVES)) continue;
                frontier.add(neighbor);
                visited.add(neighbor);
            }
        }
        cir.setReturnValue(FluidStack.EMPTY);
    }
}
