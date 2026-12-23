package com.twispan.create_encapsulated.extras.lin;

import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

public class StupidApple {
    public static void stupidApple(Pokemon pokemon, ItemStack received) {
        if (!pokemon.getSpecies().getName().equalsIgnoreCase("dipplin")) return;
        if (!received.is(Items.TORCH)) return;

        ServerPlayer player = pokemon.getOwnerPlayer();
        if (player == null) return;

        PacketDistributor.sendToPlayer(player, ApplePayload.INSTANCE);
    }
}
