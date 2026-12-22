package com.twispan.create_encapsulated.registries;

import com.cobblemon.mod.common.CobblemonBlocks;
import com.cobblemon.mod.common.api.berry.Berry;
import com.cobblemon.mod.common.block.BerryBlock;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.extras.potato_cannons.PlantBerry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public class ModPotatoProjectileTypes {
    public static void bootstrap(BootstrapContext<PotatoCannonProjectileType> ctx) {
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof BerryBlock)) continue;

            Item item = block.asItem();
            if (item == Items.AIR) continue;
            String name = BuiltInRegistries.BLOCK.getKey(block).getPath();

            register(ctx, name, new PotatoCannonProjectileType.Builder()
                    .damage(5)
                    .reloadTicks(15)
                    .knockback(1)
                    .velocity(1.25f)
                    .renderTumbling()
                    .onBlockHit(new PlantBerry(block))
                    .addItems(item)
                    .build());
        }
    }

    private static void register(BootstrapContext<PotatoCannonProjectileType> ctx, String name,
                                 PotatoCannonProjectileType type) {
        ctx.register(ResourceKey.create(CreateRegistries.POTATO_PROJECTILE_TYPE,
                ResourceLocation.fromNamespaceAndPath(CreateEncapsulated.MODID, name)), type);
    }
}
