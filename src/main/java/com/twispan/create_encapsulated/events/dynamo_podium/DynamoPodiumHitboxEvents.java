package com.twispan.create_encapsulated.events.dynamo_podium;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.block.dynamo_podium.DynamoPodiumBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = CreateEncapsulated.MODID)
public class DynamoPodiumHitboxEvents {

    @SubscribeEvent
    public static void onHighlight(RenderHighlightEvent.Block event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        BlockPos pos = event.getTarget().getBlockPos();
        BlockState state = mc.level.getBlockState(pos);
        if (!(state.getBlock() instanceof DynamoPodiumBlock)
                || DynamoPodiumBlock.getStateOf(state) == DynamoPodiumBlock.DynamoPodiumState.EMPTY) return;

        event.setCanceled(true);
        Vec3 cam = event.getCamera().getPosition();
        VertexConsumer vc = event.getMultiBufferSource().getBuffer(RenderType.lines());
        PoseStack ps = event.getPoseStack();
        ps.pushPose();
        ps.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
        for (AABB box : DynamoPodiumBlock.SHAPE.toAabbs()) {
            LevelRenderer.renderLineBox(ps, vc, box, 0f, 0f, 0f, 0.4f);
        }
        ps.popPose();
    }

    @SubscribeEvent
    public static void onAttack(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return;
        BlockState state = mc.level.getBlockState(hit.getBlockPos());
        if (!(state.getBlock() instanceof DynamoPodiumBlock)
                || DynamoPodiumBlock.getStateOf(state) == DynamoPodiumBlock.DynamoPodiumState.EMPTY) return;

        double localY = hit.getLocation().y - hit.getBlockPos().getY();
        if (localY > 7.0 / 16.0 + 1.0E-4) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }
}
