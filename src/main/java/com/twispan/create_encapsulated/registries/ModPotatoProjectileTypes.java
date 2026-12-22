package com.twispan.create_encapsulated.registries;

import com.cobblemon.mod.common.CobblemonItems;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.twispan.create_encapsulated.CreateEncapsulated;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class ModPotatoProjectileTypes {
    public static void bootstrap(BootstrapContext<PotatoCannonProjectileType> ctx) {
        register(ctx, "poke_ball", new PotatoCannonProjectileType.Builder()
                .reloadTicks(15)
                .velocity(1.25f)
                .addItems(CobblemonItems.POKE_BALL)
                .build());
    }

    private static void register(BootstrapContext<PotatoCannonProjectileType> ctx, String name,
                                 PotatoCannonProjectileType type) {
        ctx.register(ResourceKey.create(CreateRegistries.POTATO_PROJECTILE_TYPE,
                ResourceLocation.fromNamespaceAndPath(CreateEncapsulated.MODID, name)), type);
    }
}
