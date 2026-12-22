package com.twispan.create_encapsulated.events;

import com.cobblemon.mod.common.CobblemonEntities;
import com.cobblemon.mod.common.entity.pokeball.EmptyPokeBallEntity;
import com.cobblemon.mod.common.item.PokeBallItem;
import com.cobblemon.mod.common.pokeball.PokeBall;
import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import com.twispan.create_encapsulated.CreateEncapsulated;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = CreateEncapsulated.MODID)
public class PotatoCannonPokeballThrow {
    @SubscribeEvent
    public static void replaceThrownPokeballWithEmptyPokeballEntity(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof PotatoProjectileEntity projectile)) return;
        if (event.loadedFromDisk()) return;

        Entity thrower = projectile.getOwner();
        if (!(thrower instanceof ServerPlayer player)) return;

        Item thrownPokeball = projectile.getItem().getItem();
        if (!(thrownPokeball instanceof PokeBallItem ballItem)) return;
        PokeBall ball = ballItem.getPokeBall();

        Vec3 pos = projectile.position();
        Vec3 deltaMovement = projectile.getDeltaMovement();

        EmptyPokeBallEntity pokeBall =
                new EmptyPokeBallEntity(ball, event.getLevel(), player, CobblemonEntities.EMPTY_POKEBALL);

        pokeBall.setDeltaMovement(deltaMovement);
        pokeBall.setPos(pos);

        event.setCanceled(true);

        Level level = event.getLevel();
        level.addFreshEntity(pokeBall);
    }
}
