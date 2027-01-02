package com.twispan.create_encapsulated.events.morpeko_wheel;

import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.block.morpeko_wheel.MorpekoWheelBlock;
import com.twispan.create_encapsulated.block.morpeko_wheel.entity.MorpekoWheelBlockEntity;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = CreateEncapsulated.MODID)
public class MorpekoRetrieval {
    @SubscribeEvent
    public static void wheelDestroyed(BlockEvent.BreakEvent event) {
        if (!(event.getState().getBlock() instanceof MorpekoWheelBlock)
                || MorpekoWheelBlock.getStateOf(event.getState()) == MorpekoWheelBlock.MorpekoWheelState.EMPTY) return;
        if (!(event.getLevel().getBlockEntity(event.getPos()) instanceof MorpekoWheelBlockEntity wheel)) return;
        if (!wheel.canReturnPokemon()) {
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(
                    Component.literal("Your party and PC are full!"), true);
        }
    }
}
