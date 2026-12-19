package com.twispan.create_encapsulated.events.dynamo_podium;

import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.block.dynamo_podium.DynamoPodiumBlock;
import com.twispan.create_encapsulated.block.dynamo_podium.entity.DynamoPodiumBlockEntity;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = CreateEncapsulated.MODID)
public class DynamoMonRetrieval {
    @SubscribeEvent
    public static void PodiumDestroyed(BlockEvent.BreakEvent event) {
        if (!(event.getState().getBlock() instanceof DynamoPodiumBlock)
                || DynamoPodiumBlock.getStateOf(event.getState()) == DynamoPodiumBlock.DynamoPodiumState.EMPTY) return;
        if (!(event.getLevel().getBlockEntity(event.getPos()) instanceof DynamoPodiumBlockEntity podium)) return;
        if (!podium.canReturnPokemon()) {
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(
                    Component.literal("Your party and PC are full!"), true);
        }
    }
}
