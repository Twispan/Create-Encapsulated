package com.twispan.create_encapsulated.extras.potato_cannons;

import com.cobblemon.mod.common.block.BerryBlock;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileBlockHitAction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public record PlantBerry(Holder<Block> berryPlant) implements PotatoProjectileBlockHitAction {
    public static final MapCodec<PlantBerry> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BuiltInRegistries.BLOCK.holderByNameCodec().fieldOf("block").forGetter(PlantBerry::berryPlant)
    ).apply(i, PlantBerry::new));

    public PlantBerry(Block berryBlock) {
        this(berryBlock.builtInRegistryHolder());
    }

    @Override
    public boolean execute(LevelAccessor level, ItemStack projectile, BlockHitResult ray) {
        if (level.isClientSide()) return true;

        BlockPos hitPos = ray.getBlockPos();
        if (level instanceof Level l && !l.isLoaded(hitPos)) return true;

        Direction face = ray.getDirection();
        if (face != Direction.UP) return false;

        BlockPos placePos = hitPos.relative(face);
        if (!level.getBlockState(placePos).canBeReplaced()) return false;
        if (!(berryPlant.value() instanceof BerryBlock)) return false;

        BlockState berryState = berryPlant.value().defaultBlockState();
        if (!berryState.canSurvive(level, placePos)) return false;

        level.setBlock(placePos, berryState, Block.UPDATE_ALL);
        return true;
    }

    @Override
    public MapCodec<? extends PotatoProjectileBlockHitAction> codec() {
        return CODEC;
    }
}
