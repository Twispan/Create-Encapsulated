package com.twispan.create_encapsulated.events;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.util.dynamo_podium.DynamoPodiumHelperServer;
import com.twispan.create_encapsulated.util.morpeko_wheel.MorpekoWheelHelperServer;
import com.twispan.create_encapsulated.util.slugma_burner.SlugmaBurnerHelperServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;

@EventBusSubscriber(modid = CreateEncapsulated.MODID, value = Dist.CLIENT)
public class HideStoringPokemon {

    private static boolean isStorageSpecies(PokemonEntity p) {
        Pokemon mon = p.getPokemon();
        return SlugmaBurnerHelperServer.isSlugma(mon)
                || DynamoPodiumHelperServer.isValidMon(mon)
                || MorpekoWheelHelperServer.isMorpeko(mon);
    }

    private static boolean isStoring(PokemonEntity p) {
        return p.isNoAi() && p.isNoGravity() && p.getBeamMode() != 3 && isStorageSpecies(p);
    }

    @SubscribeEvent
    public static void onRender(RenderLivingEvent.Pre<?, ?> event) {
        if (event.getEntity() instanceof PokemonEntity p && isStoring(p)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onNameTagRender(RenderNameTagEvent event) {
        if (event.getEntity() instanceof PokemonEntity p && p.isNoAi() && isStorageSpecies(p)) {
            event.setCanRender(TriState.FALSE);
        }
    }
}
