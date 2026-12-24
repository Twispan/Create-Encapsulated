package com.twispan.create_encapsulated.block.dynamo_podium;

import com.cobblemon.mod.common.item.berry.BerryItem;
import com.cobblemon.mod.common.item.interactive.CandyItem;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.foundation.block.IBE;
import com.twispan.create_encapsulated.block.dynamo_podium.entity.DynamoPodiumBlockEntity;
import com.twispan.create_encapsulated.registries.blocks.ModBlockEntities;
import com.twispan.create_encapsulated.registries.blocks.ModBlocks;
import net.createmod.catnip.lang.Lang;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DynamoPodiumBlock extends KineticBlock implements IBE<DynamoPodiumBlockEntity> {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<DynamoPodiumState> STATE =
            EnumProperty.create("podium_state", DynamoPodiumState.class);

    private static final VoxelShape BASE_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 5.0, 16.0);
    private static final VoxelShape PODIUM_SHAPE = Block.box(1.0, 5.0, 1.0, 15.0, 7.0, 15.0);
    public static final VoxelShape SHAPE = Shapes.or(BASE_SHAPE, PODIUM_SHAPE);
    private static final VoxelShape WITH_MON =
            Shapes.or(SHAPE, Block.box(3, 7, 3, 13, 15, 13));

    public DynamoPodiumBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(STATE, DynamoPodiumState.EMPTY)
        );
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level,
                                           @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return getStateOf(state) == DynamoPodiumState.EMPTY ? SHAPE : WITH_MON;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, STATE);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Class<DynamoPodiumBlockEntity> getBlockEntityClass() {
        return DynamoPodiumBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DynamoPodiumBlockEntity> getBlockEntityType() {
        return ModBlockEntities.DYNAMO_PODIUM.get();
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
                    && level.getBlockEntity(pos) instanceof DynamoPodiumBlockEntity be
                    && be.tryFeedXPCandy(serverPlayer, stack);

            return fed ? ItemInteractionResult.SUCCESS : ItemInteractionResult.FAIL;
        }
        if (!(stack.getItem() instanceof BerryItem))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;

        InteractionResultHolder<ItemStack> res = tryUseItem(level, pos, stack, false);
        if (res.getResult() == InteractionResult.FAIL)
            return ItemInteractionResult.FAIL;

        if (!player.isCreative()) stack.shrink(1);
        return ItemInteractionResult.SUCCESS;
    }

    public static int getLight(BlockState state) {
        DynamoPodiumState dpState = state.getValue(STATE);
        return switch (dpState) {
            case EMPTY -> 0;
            case IDLE -> 8;
            default -> 15;
        };
    }

     public static InteractionResultHolder<ItemStack> tryUseItem(Level level, BlockPos pos,
                                                                 ItemStack stack, boolean simulate) {
         if (!(level.getBlockEntity(pos) instanceof DynamoPodiumBlockEntity podium))
             return InteractionResultHolder.fail(ItemStack.EMPTY);
         if (!podium.tryFeedBerry(stack, simulate))
             return InteractionResultHolder.fail(ItemStack.EMPTY);

         ItemStack remainder = stack.copy();
         remainder.shrink(1);
         return InteractionResultHolder.success(remainder);
    }

    public static DynamoPodiumState getStateOf(BlockState state) {
        return state.hasProperty(DynamoPodiumBlock.STATE) ?
                state.getValue(DynamoPodiumBlock.STATE) :
                DynamoPodiumState.EMPTY;
    }

    public enum DynamoPodiumState implements StringRepresentable {
        EMPTY, IDLE, CHARGED, SUPER_CHARGED;

        public boolean stateIsAtLeast(DynamoPodiumState state) {
            return this.ordinal() >= state.ordinal();
        }

        @Override
        public @NotNull String getSerializedName() { return Lang.asId(name()); }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean pIsMoving) {
        if (!level.isClientSide
                && !state.is(newState.getBlock())
                && getStateOf(state) != DynamoPodiumState.EMPTY
                && level.getBlockEntity(pos) instanceof DynamoPodiumBlockEntity podium) {
            podium.returnToOwner();
        }
        super.onRemove(state, level, pos, newState, pIsMoving);
    }

    public static LootTable.@NotNull Builder buildLootTable() {
        LootItemCondition.Builder survivesExplosion = ExplosionCondition.survivesExplosion();
        DynamoPodiumBlock block = (DynamoPodiumBlock) ModBlocks.DYNAMO_PODIUM.get();
        LootTable.Builder builder = LootTable.lootTable();
        LootPool.Builder poolBuilder = LootPool.lootPool();

        for (DynamoPodiumState state : DynamoPodiumState.values()) {
            poolBuilder.add(LootItem.lootTableItem(block)
                    .when(survivesExplosion)
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                            .setProperties(StatePropertiesPredicate.Builder.properties()
                                    .hasProperty(STATE, state))));
        }

        builder.withPool(poolBuilder.setRolls(ConstantValue.exactly(1)));
        return builder;
    }
}
