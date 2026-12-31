package com.twispan.create_encapsulated.util.morpeko_wheel;

import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

import javax.annotation.Nullable;

public class MorpekoWheelHelperServer {
    public static Pokemon getDefaultMorpeko(@Nullable ServerPlayer player) {
        try {
            PokemonProperties props = new PokemonProperties();
            props.setSpecies("Morpeko");
            props.setOriginalTrainer(player != null ? player.getGameProfile().getName() : "MissingNo.");
            return props.create();
        } catch(Exception ignored) {
            return null;
        }
    }

    public static boolean isMorpeko(Pokemon pokemon) {
        return pokemon.getSpecies().getName().equals("Morpeko");
    }

    public static void savePokemon(CompoundTag tag, RegistryAccess registryAccess, Pokemon pokemon) {
        tag.put("pokemon", pokemon.saveToNBT(registryAccess, new CompoundTag()));
    }
}
