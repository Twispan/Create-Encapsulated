package com.twispan.create_encapsulated.block.dynamo_podium.renderer;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.twispan.create_encapsulated.block.dynamo_podium.DynamoPodiumBlock;
import com.twispan.create_encapsulated.block.dynamo_podium.entity.DynamoPodiumBlockEntity;
import com.twispan.create_encapsulated.util.BlockPokemonState;
import com.twispan.create_encapsulated.util.dynamo_podium.DynamoPodiumHelperClient;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

public class DynamoPodiumRenderer extends KineticBlockEntityRenderer<DynamoPodiumBlockEntity> {
    private static final boolean WHOLE_MON_FOLLOWS_HEAD = false;

    public DynamoPodiumRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(DynamoPodiumBlockEntity be, float partialTicks,
                              PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        DynamoPodiumBlock.DynamoPodiumState state = be.getStateFromBlock();
        if (state == DynamoPodiumBlock.DynamoPodiumState.EMPTY) return;

        Pokemon pokemon = be.getPokemon();
        if (pokemon == null) return;

        float headAngleRad = AngleHelper.rad(be.getHeadAngle().getValue(partialTicks));
        float bodyAngleDeg = WHOLE_MON_FOLLOWS_HEAD
                ? AngleHelper.deg(headAngleRad)
                : be.getBodyAngle().getValue(partialTicks);

        renderShared(ms, null, buffer, be.getLevel(), state, pokemon,
                be.blockState, bodyAngleDeg, headAngleRad, partialTicks);
    }

    public static void renderShared(PoseStack ms, @Nullable PoseStack mt, MultiBufferSource source, Level level,
                                    DynamoPodiumBlock.DynamoPodiumState dpState, Pokemon pokemon,
                                    BlockPokemonState bps, float bodyAngleDeg, float headAngleRad,
                                    float partialTicks)  {
        boolean charged = dpState.stateIsAtLeast(DynamoPodiumBlock.DynamoPodiumState.CHARGED);
        boolean superCharged = dpState.stateIsAtLeast(DynamoPodiumBlock.DynamoPodiumState.SUPER_CHARGED);
        String pose = !charged ? "idle" : superCharged ? "superCharged" : "active";

        Set<String> aspects = new HashSet<>(pokemon.getAspects());
        aspects.add(superCharged ? "superCharged" : "podium");

        ms.pushPose();
        if (mt != null) {
            ms.last().pose().mul(mt.last().pose());
            ms.last().normal().mul(mt.last().normal());
        }

        DynamoPodiumHelperClient.drawPokemon(
                level, pokemon.getSpecies(), aspects, pose, ms, bps, source,
                AngleHelper.deg(headAngleRad), bodyAngleDeg,
                0f, -0.1f, 0.2f,
                partialTicks, LightTexture.FULL_BRIGHT);
        ms.popPose();
    }
}
