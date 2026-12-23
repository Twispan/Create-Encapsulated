package com.twispan.create_encapsulated.advancements.podium;

import com.cobblemon.mod.common.api.berry.Berry;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.twispan.create_encapsulated.block.dynamo_podium.entity.DynamoPodiumBlockEntity;
import com.twispan.create_encapsulated.registries.ModTriggers;
import com.twispan.create_encapsulated.util.BerryHelper;
import com.twispan.create_encapsulated.util.dynamo_podium.DynamoPodiumHelperServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class PodiumHooks {
    public static void onPokemonStore(ServerPlayer player, ServerLevel level, BlockPos pos, Pokemon pokemon) {
        if (player == null || level == null || player.hasDisconnected() || pos == null || pokemon == null) return;
        if (!DynamoPodiumHelperServer.isValidMon(pokemon)) return;
        if (!(level.getBlockEntity(pos) instanceof DynamoPodiumBlockEntity)) return;

        ModTriggers.STORE_MON_IN_PODIUM.get().trigger(player);
    }

    // This hook feels redundant as the Pokémon likes or dislikes logic is already implemented on the block entity.
    public static void onFeed(ServerPlayer player, Pokemon pokemon, Berry berry) {
        if (player == null || player.hasDisconnected()  || pokemon == null || berry == null) return;
        boolean trigger = BerryHelper.likesBerry(berry, pokemon.getNature());

        if (trigger) ModTriggers.FEED_PREFERRED_BERRY.get().trigger(player);
    }
}
