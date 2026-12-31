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
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (state == DynamoPodiumBlock.DynamoPodiumState.EMPTY) return;

        Pokemon pokemon = be.getPokemon();
        if (pokemon == null) return;

        Direction facing = be.getBlockState().getValue(DynamoPodiumBlock.FACING);
        Set<String> syncedAspects = be.getRenderAspects();

        ms.pushPose();
        ms.translate(0.5, 0.4375, 0.5);
        renderShared(ms, null, buffer, be.getLevel(), state, syncedAspects,
                pokemon, be.blockState, facing.toYRot(), partialTicks);
        ms.popPose();
    }

    public static void renderShared(PoseStack ms, @Nullable PoseStack mt, MultiBufferSource source, Level level,
                                    DynamoPodiumBlock.DynamoPodiumState dpState, Set<String> syncedAspects,
                                    Pokemon pokemon, BlockPokemonState bps, float bodyYaw, float partialTicks)  {
        String pose = switch (dpState) {
            case EMPTY, IDLE -> "sleep";
            case CHARGED -> "active";
            case SUPER_CHARGED -> "super_charged";
        };

        Set<String> aspects = new HashSet<>(pokemon.getAspects());
        aspects.addAll(syncedAspects);
        aspects.add("podium");

        ms.pushPose();
        if (mt != null) {
            ms.last().pose().mul(mt.last().pose());
            ms.last().normal().mul(mt.last().normal());
        }

        if (pokemon.getSpecies().getName().equalsIgnoreCase("pikachu")) {
            ms.scale(0.7f, 0.7f, 0.7f);
        }

        DynamoPodiumHelperClient.drawPokemon(
                level, pokemon.getSpecies(), aspects, pose, ms, bps, source,
                bodyYaw, partialTicks, LightTexture.FULL_BRIGHT);
        ms.popPose();
    }
}
