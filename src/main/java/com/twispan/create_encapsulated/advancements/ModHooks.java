package com.twispan.create_encapsulated.advancements;

import com.twispan.create_encapsulated.registries.ModTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ModHooks {
    public static void onSaccharinePump(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        Vec3 center = Vec3.atCenterOf(pos);

        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(center) <= 16 * 16) {
                ModTriggers.PUMP_FROM_SACCHARINE_LEAF.get().trigger(player);
            }
        }
    }

    public static void onMonCapture(ServerPlayer player) {
        if (player == null || player.level().isClientSide || player.hasDisconnected()) return;

        ModTriggers.CAPTURE_MON_WITH_CANNON.get().trigger(player);
    }
}
