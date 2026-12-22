package com.twispan.create_encapsulated.registries;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileBlockHitAction;
import com.simibubi.create.api.registry.CreateRegistries;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.extras.potato_cannons.PlantBerry;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModPotatoProjectileBlockHitActions {
    public static final DeferredRegister<MapCodec<? extends PotatoProjectileBlockHitAction>> BLOCK_HIT_ACTIONS =
            DeferredRegister.create(CreateRegistries.POTATO_PROJECTILE_BLOCK_HIT_ACTION,
                    CreateEncapsulated.MODID);

    static {
        BLOCK_HIT_ACTIONS.register("plant_berry", () -> PlantBerry.CODEC);
    }
}
