package com.twispan.create_encapsulated.network;

import com.twispan.create_encapsulated.CreateEncapsulated;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = CreateEncapsulated.MODID)
public class SprintStateSync {
    private static boolean lastSent = false;

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
                SprintStatePayload.TYPE,
                SprintStatePayload.STREAM_CODEC,
                (payload, ctx) -> ClientTickState.sprinting = payload.sprinting());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        boolean sprinting = event.getServer().tickRateManager().isSprinting();
        if (sprinting != lastSent) {
            lastSent = sprinting;
            PacketDistributor.sendToAllPlayers(new SprintStatePayload(sprinting));
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            PacketDistributor.sendToPlayer(sp, new SprintStatePayload(lastSent));
        }
    }
}