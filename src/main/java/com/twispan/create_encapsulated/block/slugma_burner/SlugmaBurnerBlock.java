package com.twispan.create_encapsulated.block.slugma_burner;

import com.cobblemon.mod.common.item.interactive.CandyItem;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.twispan.create_encapsulated.block.slugma_burner.entity.SlugmaBurnerBlockEntity;
import com.twispan.create_encapsulated.registries.ModComponents;
import com.twispan.create_encapsulated.registries.blocks.ModBlockEntities;
import com.twispan.create_encapsulated.registries.blocks.ModBlocks;

import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


public class SlugmaBurnerBlock extends BlazeBurnerBlock {
    public SlugmaBurnerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    public @NotNull BlockState getStateForPlacement(BlockPlaceContext context) {
        assert context.getPlayer() != null;
        return getStateForPlacement(context.getPlayer());
    }

    private BlockState getStateForPlacement(Player player) {
        BlockState defaultState = defaultBlockState();
        HeatLevel initialHeat = HeatLevel.SMOULDERING;
        assert player != null;
        return defaultState.setValue(HEAT_LEVEL, initialHeat)
                .setValue(FACING, player.getDirection().getOpposite());
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return super.newBlockEntity(pos, state);
    }

    @Override
    public @NotNull BlockEntityType<? extends BlazeBurnerBlockEntity> getBlockEntityType() {
        return ModBlockEntities.SLUGMA_BURNER.get();
    }

    public static LootTable.@NotNull Builder buildLootTable() {
        LootItemCondition.Builder survivesExplosion = ExplosionCondition.survivesExplosion();
        SlugmaBurnerBlock block = (SlugmaBurnerBlock) ModBlocks.SLUGMA_BURNER.get();
        LootTable.Builder builder = LootTable.lootTable();
        LootPool.Builder poolBuilder = LootPool.lootPool();
        for (HeatLevel level : HeatLevel.values()) {
            ItemLike drop = level == HeatLevel.NONE ? AllItems.EMPTY_BLAZE_BURNER.get() : ModBlocks.SLUGMA_BURNER.get();
            poolBuilder.add(LootItem.lootTableItem(drop)
                    .when(survivesExplosion)
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                            .setProperties(StatePropertiesPredicate.Builder.properties()
                                    .hasProperty(HEAT_LEVEL, level)))
                    .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                            .include(ModComponents.POKEMON.get())));
        }

        builder.withPool(poolBuilder.setRolls(ConstantValue.exactly(1)));
        return builder;
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(@NotNull ItemStack stack, @NotNull BlockState state,
                                                       @NotNull Level level, @NotNull BlockPos pos,
                                                       @NotNull Player player, @NotNull InteractionHand hand,
                                                       @NotNull BlockHitResult hitResult) {
        if (stack.getItem() instanceof CandyItem) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;

            boolean fed = player instanceof ServerPlayer serverPlayer
                    && level.getBlockEntity(pos) instanceof SlugmaBurnerBlockEntity be
                    && be.tryFeedXPCandy(serverPlayer, stack);

            return fed ? ItemInteractionResult.SUCCESS : ItemInteractionResult.FAIL;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public @NotNull ItemStack getCloneItemStack(@NotNull BlockState state, @NotNull HitResult target,
                                                @NotNull LevelReader level, @NotNull BlockPos pos,
                                                @NotNull Player player) {
        return ModBlocks.SLUGMA_BURNER.toStack();
    }

    public static int getLight(BlockState state) {
        HeatLevel level = state.getValue(HEAT_LEVEL);
        return switch (level) {
            case NONE -> 0;
            case SMOULDERING -> 8;
            default -> 15;
        };
    }

    @Override
    public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state,
                            @Nullable LivingEntity placer, @NotNull ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide || !(placer instanceof ServerPlayer player)) return;
        if (level.getBlockEntity(pos) instanceof SlugmaBurnerBlockEntity blockEntity && blockEntity.getOwnerUUID() == null) {
            blockEntity.setOwner(player.getUUID(), player.getGameProfile().getName());
            blockEntity.notifyUpdate();
        }
    }
}
