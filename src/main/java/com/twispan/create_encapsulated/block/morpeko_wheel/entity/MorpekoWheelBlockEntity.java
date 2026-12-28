package com.twispan.create_encapsulated.block.morpeko_wheel.entity;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.twispan.create_encapsulated.block.morpeko_wheel.MorpekoWheelBlock;
import com.twispan.create_encapsulated.registries.blocks.ModBlockEntities;
import com.twispan.create_encapsulated.util.BlockPokemonState;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public class MorpekoWheelBlockEntity extends KineticBlockEntity {
    public BlockPokemonState bps;

    protected LerpedFloat bodyAngle;
    protected LerpedFloat headAngle;

    private Pokemon pokemon;

    private UUID ownerUUID;
    private String ownerName;

    private int boostTicks;
    private int boostEnd;
    protected float stressGenned;
    protected float rpm;

    private static final int MIN_MAX_TICKS = 12000; // 10m
    private static final int LV25_MAX_TICKS = 18000; // 15m
    private static final int LV50_MAX_TICKS = 24000; // 20m
    private static final int MAX_MAX_TICKS = 36000; // 30m

    private static final int PREFERRED_TICKS = 6000; // 5m
    private static final int NEUTRAL_TICKS = 3000; // 2m30s
    private static final int DISLIKED_TICKS = 1500; // 1m15s

    private static final float PREFERRED_SU = 2048f;
    private static final float NEUTRAL_SU = 1024f;
    private static final float DISLIKED_SU = 512f;

    private static final float PREFERRED_RPM = 48f;
    private static final float NEUTRAL_RPM = 32f;
    private static final float DISLIKES_RPM = 16f;

    public MorpekoWheelBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
        bps = new BlockPokemonState();
        bodyAngle = LerpedFloat.angular();
        bodyAngle.startWithValue((AngleHelper.horizontalAngle(state.getOptionalValue(MorpekoWheelBlock.FACING)
                .orElse(Direction.SOUTH)) + 180) % 360);

        headAngle = LerpedFloat.angular();
        headAngle.startWithValue((AngleHelper.horizontalAngle(state.getOptionalValue(MorpekoWheelBlock.FACING)
                .orElse(Direction.SOUTH)) + 180) % 360);
    }

    public MorpekoWheelBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.MORPEKO_WHEEL.get(), pos, state);
    }


}
