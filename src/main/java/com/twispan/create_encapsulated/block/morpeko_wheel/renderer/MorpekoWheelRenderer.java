package com.twispan.create_encapsulated.block.morpeko_wheel.renderer;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.twispan.create_encapsulated.block.morpeko_wheel.MorpekoWheelBlock;
import com.twispan.create_encapsulated.block.morpeko_wheel.entity.MorpekoWheelBlockEntity;
import com.twispan.create_encapsulated.client.morpeko_wheel.MorpekoWheelPartials;
import com.twispan.create_encapsulated.util.BlockPokemonState;
import com.twispan.create_encapsulated.util.morpeko_wheel.MorpekoWheelHelperClient;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

public class MorpekoWheelRenderer extends KineticBlockEntityRenderer<MorpekoWheelBlockEntity> {

    public MorpekoWheelRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(MorpekoWheelBlockEntity be, BlockState state) {
        return CachedBuffers.partialFacing(MorpekoWheelPartials.MORPEKO_WHEEL, state,
                state.getValue(MorpekoWheelBlock.FACING).getOpposite());
    }

    @Override
    protected void renderSafe(MorpekoWheelBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (!VisualizationManager.supportsVisualization(be.getLevel())) {
            BlockState state = be.getBlockState();
            float degrees = (AnimationTickHolder.getRenderTime(be.getLevel()) * be.getSpeed() * 3f / 10) % 360;

            kineticRotationTransform(getRotatedModel(be, state), be,
                    getRotationAxisOf(be), AngleHelper.rad(degrees), light)
                    .renderInto(ms, buffer.getBuffer(getRenderType(be, state)));
        }
        MorpekoWheelBlock.MorpekoWheelState state = be.getStateFromBlock();
        if (state == MorpekoWheelBlock.MorpekoWheelState.EMPTY) return;

        Pokemon pokemon = be.getPokemon();
        if (pokemon == null) return;

        float headAngle = be.getHeadAngle().getValue(partialTicks);
        float bodyAngle = be.getBodyAngle().getValue(partialTicks);

        float animSpeed = 1f;
        if (state == MorpekoWheelBlock.MorpekoWheelState.RUNNING) {
            float rpm = Math.abs(be.getSpeed());
            animSpeed = rpm >= 48 ? 5f : rpm >= 32 ? 2.5f : 1.25f;
        }

        ms.pushPose();
        ms.translate(0.5, 0.13, 0.5);
        renderShared(ms, null, buffer, be.getLevel(), state, pokemon,
                animSpeed, be.bps, bodyAngle, headAngle, partialTicks, be);
        ms.popPose();
    }

    public static void renderShared(PoseStack ms, @Nullable PoseStack mt, MultiBufferSource bufferSource, Level level,
                                    MorpekoWheelBlock.MorpekoWheelState state, Pokemon pokemon, float animSpeed,
                                    BlockPokemonState bps, float bodyYaw, float headYaw, float partialTicks,
                                    MorpekoWheelBlockEntity be) {
        String pose = switch (state) {
            case EMPTY, IDLE -> "idle";
            case RUNNING -> "running";
        };

        Set<String> aspects = new HashSet<>(pokemon.getAspects());
        aspects.add("wheel");
        if (state == MorpekoWheelBlock.MorpekoWheelState.IDLE || be.getRemainingTicks() <= 600) {
            aspects.add("hangry-mode");
        }

        ms.pushPose();
        if (mt != null) {
            ms.last().pose().mul(mt.last().pose());
            ms.last().normal().mul(mt.last().normal());
        }

        MorpekoWheelHelperClient.drawPokemon(level, pokemon.getSpecies(), aspects, pose, ms, animSpeed,
                bps, bufferSource, headYaw, bodyYaw, partialTicks, LightTexture.FULL_BRIGHT);
        ms.popPose();
    }
}
