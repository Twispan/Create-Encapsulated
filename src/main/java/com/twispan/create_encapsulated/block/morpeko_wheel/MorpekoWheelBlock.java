package com.twispan.create_encapsulated.block.morpeko_wheel;

import com.cobblemon.mod.common.item.berry.BerryItem;
import com.cobblemon.mod.common.item.interactive.CandyItem;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.twispan.create_encapsulated.block.morpeko_wheel.entity.MorpekoWheelBlockEntity;
import com.twispan.create_encapsulated.registries.blocks.ModBlockEntities;
import net.createmod.catnip.lang.Lang;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MorpekoWheelBlock extends KineticBlock implements IBE<MorpekoWheelBlockEntity> {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<MorpekoWheelState> STATE =
            EnumProperty.create("wheel_state", MorpekoWheelState.class);
    public static final BooleanProperty GROUNDED = BooleanProperty.create("grounded");

    private static final VoxelShape SHAPE_NORTH = Block.box(0, 0, 3, 16, 16, 16);
    private static final VoxelShape SHAPE_SOUTH = Block.box(0, 0, 0, 16, 16, 13);
    private static final VoxelShape SHAPE_WEST = Block.box(3, 0, 0, 16, 16, 16);
    private static final VoxelShape SHAPE_EAST = Block.box(0, 0, 0, 13, 16, 16);


    public MorpekoWheelBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(STATE, MorpekoWheelState.EMPTY)
                .setValue(GROUNDED, false));
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level,
                                           @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return switch(state.getValue(FACING)) {
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, STATE, GROUNDED));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(GROUNDED, isGrounded(context.getLevel(), context.getClickedPos()));
    }

    @Override
    protected @NotNull BlockState updateShape(@NotNull BlockState state, @NotNull Direction direction,
                                              @NotNull BlockState neighborState, @NotNull LevelAccessor level,
                                              @NotNull BlockPos pos, @NotNull BlockPos neighborPos) {
        if (direction == Direction.DOWN)
            return state.setValue(GROUNDED, isGrounded(level, pos));
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    private boolean isGrounded(LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public Class<MorpekoWheelBlockEntity> getBlockEntityClass() {
        return MorpekoWheelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MorpekoWheelBlockEntity> getBlockEntityType() {
        return ModBlockEntities.MORPEKO_WHEEL.get();
    }

    public static MorpekoWheelBlock.MorpekoWheelState getStateOf(BlockState state) {
        return state.hasProperty(MorpekoWheelBlock.STATE) ?
                state.getValue(MorpekoWheelBlock.STATE) :
                MorpekoWheelBlock.MorpekoWheelState.EMPTY;
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(@NotNull ItemStack stack, @NotNull BlockState state,
                                                       @NotNull Level level, @NotNull BlockPos pos,
                                                       @NotNull Player player, @NotNull InteractionHand hand,
                                                       @NotNull BlockHitResult hitResult) {
        if (stack.getItem() instanceof CandyItem) {
            if (level.isClientSide) return ItemInteractionResult.SUCCESS;

            boolean fed = player instanceof ServerPlayer serverPlayer
                    && level.getBlockEntity(pos) instanceof MorpekoWheelBlockEntity wheel
                    && wheel.tryFeedXPCandy(serverPlayer, stack);

            return fed ? ItemInteractionResult.SUCCESS : ItemInteractionResult.FAIL;
        }
        if (!(stack.getItem() instanceof BerryItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;

        InteractionResultHolder<ItemStack> res = tryUseItem(level, pos, stack, false);
        if (res.getResult() == InteractionResult.FAIL)
            return ItemInteractionResult.FAIL;

        if (!player.isCreative()) stack.shrink(1);
        return ItemInteractionResult.SUCCESS;
    }

    public static InteractionResultHolder<ItemStack> tryUseItem(Level level, BlockPos pos,
                                                                ItemStack stack, boolean simulate) {
        if (!(level.getBlockEntity(pos) instanceof MorpekoWheelBlockEntity wheel))
            return InteractionResultHolder.fail(ItemStack.EMPTY);
        if (!wheel.tryFeedBerry(stack, simulate))
            return InteractionResultHolder.fail(ItemStack.EMPTY);

        ItemStack remainder = stack.copy();
        remainder.shrink(1);
        return InteractionResultHolder.success(remainder);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    public enum MorpekoWheelState implements StringRepresentable {
        EMPTY, IDLE, RUNNING;

        @Override
        public @NotNull String getSerializedName() { return Lang.asId(name()); }

    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockEntity entity = level.getBlockEntity(pos);
        if (!(entity instanceof MorpekoWheelBlockEntity wheel)) return InteractionResult.FAIL;

        if (!level.isClientSide) {
            Player player = context.getPlayer();
            if (!wheel.toggleReversed()) {
                if (player != null) {
                    player.displayClientMessage(Component.literal("Can't reverse the wheel's rotation, check for any sources that are conflicting with the desired rotation."), true);
                    player.playSound(SoundEvents.NOTE_BLOCK_HARP.value(), 1.0f, 0.5f);
                }
                return InteractionResult.FAIL;
            }
            IWrenchable.playRotateSound(level, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        if (!pLevel.isClientSide
                && !pState.is(pNewState.getBlock())
                && getStateOf(pState) != MorpekoWheelState.EMPTY
                && pLevel.getBlockEntity(pPos) instanceof MorpekoWheelBlockEntity wheel) {
            wheel.returnToOwner();
        }
        super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
    }
}
