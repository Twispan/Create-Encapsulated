package com.twispan.create_encapsulated.fluid.vitamins;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

public class VitaminFluidType extends FluidType {
    private final VitaminType type;

    public VitaminFluidType(Properties props, VitaminType type) {
        super(props);
        this.type = type;
    }

    public VitaminType getType() { return type; }

    @Override
    public boolean canConvertToSource(@NotNull FluidState state, @NotNull LevelReader reader, @NotNull BlockPos pos) {
        return false;
    }

    @Override
    public boolean canDrownIn(@NotNull LivingEntity entity) { return true; }

    @Override
    public boolean canExtinguish(@NotNull Entity entity) { return true; }

    @Override
    public boolean canHydrate(@NotNull Entity entity) { return false; }
}
