package com.twispan.create_encapsulated.block.morpeko_wheel;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.twispan.create_encapsulated.block.dynamo_podium.DynamoPodiumBlock;
import com.twispan.create_encapsulated.block.morpeko_wheel.entity.MorpekoWheelBlockEntity;
import net.createmod.catnip.lang.Lang;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.jetbrains.annotations.NotNull;

public class MorpekoWheelBlock extends KineticBlock implements IBE<MorpekoWheelBlockEntity> {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public MorpekoWheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return null;
    }

    @Override
    public Class<MorpekoWheelBlockEntity> getBlockEntityClass() {
        return null;
    }

    @Override
    public BlockEntityType<? extends MorpekoWheelBlockEntity> getBlockEntityType() {
        return null;
    }

    public enum MorpekoWheelState implements StringRepresentable {
        EMPTY, IDLE, GENERATING;

        public boolean stateIsAtLeast(DynamoPodiumBlock.DynamoPodiumState state) {
            return this.ordinal() >= state.ordinal();
        }

        @Override
        public @NotNull String getSerializedName() { return Lang.asId(name()); }

    }
}
