package com.twispan.create_encapsulated.events;

import com.cobblemon.mod.common.CobblemonBlockEntities;
import com.cobblemon.mod.common.block.chest.GildedChestBlock;
import com.twispan.create_encapsulated.CreateEncapsulated;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

@EventBusSubscriber(modid = CreateEncapsulated.MODID)
public class ModServerEvents {

    @SubscribeEvent
    public static void gildedChestsOnMovingContraptions(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CobblemonBlockEntities.GILDED_CHEST,
                (chest, side) -> {
                    if (chest.getBlockState().getBlock() instanceof GildedChestBlock block && block.isFake()) {
                        return null;
                    }
                    return new InvWrapper(chest);
                });
    }
}