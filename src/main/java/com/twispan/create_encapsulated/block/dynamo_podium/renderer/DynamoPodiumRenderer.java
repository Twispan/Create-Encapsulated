package com.twispan.create_encapsulated.block.dynamo_podium.renderer;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.twispan.create_encapsulated.block.dynamo_podium.DynamoPodiumBlock;
import com.twispan.create_encapsulated.block.dynamo_podium.entity.DynamoPodiumBlockEntity;
import com.twispan.create_encapsulated.client.dynamo_podium.DynamoPodiumPartials;
import com.twispan.create_encapsulated.util.BlockPokemonState;
import com.twispan.create_encapsulated.util.dynamo_podium.DynamoPodiumHelperClient;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

public class DynamoPodiumRenderer extends KineticBlockEntityRenderer<DynamoPodiumBlockEntity> {
    public DynamoPodiumRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(DynamoPodiumBlockEntity be, BlockState state) {
        return CachedBuffers.partial(DynamoPodiumPartials.PODIUM_SHAFT, state);
    }

    @Override
    protected void renderSafe(DynamoPodiumBlockEntity be, float partialTicks,
                              PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        DynamoPodiumBlock.DynamoPodiumState state = be.getStateFromBlock();
        if (state == DynamoPodiumBlock.DynamoPodiumState.EMPTY) return;

        Pokemon pokemon = be.getPokemon();
        if (pokemon == null) return;

        boolean awake = state.stateIsAtLeast(DynamoPodiumBlock.DynamoPodiumState.CHARGED);
        Direction facing = be.getBlockState().getValue(DynamoPodiumBlock.FACING);
        float facingYaw = facing.toYRot();

        float headAngleRad = awake
                ? AngleHelper.rad(be.getHeadAngle().getValue(partialTicks))
                : AngleHelper.rad(facingYaw);
        float bodyAngleDeg = awake
                ? be.getBodyAngle().getValue(partialTicks)
                : facingYaw;

        ms.pushPose();
        ms.translate(0.5, 0.4375, 0.5);

        renderShared(ms, null, buffer, be.getLevel(), state, pokemon,
                be.blockState, bodyAngleDeg, headAngleRad, partialTicks);
        ms.popPose();
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
    }

    public static void renderShared(PoseStack ms, @Nullable PoseStack mt, MultiBufferSource source, Level level,
                                    DynamoPodiumBlock.DynamoPodiumState dpState, Pokemon pokemon,
                                    BlockPokemonState bps, float bodyAngleDeg, float headAngleRad,
                                    float partialTicks)  {
        boolean charged = dpState.stateIsAtLeast(DynamoPodiumBlock.DynamoPodiumState.CHARGED);
        boolean superCharged = dpState.stateIsAtLeast(DynamoPodiumBlock.DynamoPodiumState.SUPER_CHARGED);
        String pose = !charged ? "sleep" : superCharged ? "active" : "standing";

        Set<String> aspects = new HashSet<>(pokemon.getAspects());
        aspects.add(superCharged ? "super_charged" : "podium");

        ms.pushPose();
        if (mt != null) {
            ms.last().pose().mul(mt.last().pose());
            ms.last().normal().mul(mt.last().normal());
        }

        if (pokemon.getSpecies().getName().equalsIgnoreCase("pikachu")) {
            ms.scale(0.5f, 0.5f, 0.5f);
        }

        DynamoPodiumHelperClient.drawPokemon(
                level, pokemon.getSpecies(), aspects, pose, ms, bps, source,
                AngleHelper.deg(headAngleRad), bodyAngleDeg,
                0.0f, 0.0f, 0.0f,
                partialTicks, LightTexture.FULL_BRIGHT);
        ms.popPose();
    }
}
