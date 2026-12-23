package com.twispan.create_encapsulated.events;

import com.cobblemon.mod.common.CobblemonEntities;
import com.cobblemon.mod.common.api.tags.CobblemonItemTags;
import com.cobblemon.mod.common.entity.pokeball.EmptyPokeBallEntity;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.item.PokeBallItem;
import com.cobblemon.mod.common.pokeball.PokeBall;
import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.advancements.ModHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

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

        ItemStack stack = projectile.getItem();
        float damage = 4f;
        if (stack.is(CobblemonItemTags.TIER_1_POKE_BALLS)) damage = 5f;
        else if (stack.is(CobblemonItemTags.TIER_2_POKE_BALLS)) damage = 7f;
        else if (stack.is(CobblemonItemTags.TIER_3_POKE_BALLS)) damage = 10f;
        else if (stack.is(CobblemonItemTags.TIER_4_POKE_BALLS)) damage = 14f;
        else if (stack.is(CobblemonItemTags.TIER_5_POKE_BALLS)) damage = 20f;

        pokeBall.getPersistentData().putBoolean("create_encapsulated:shot_from_cannon", true);
        pokeBall.getPersistentData().putFloat("create_encapsulated:pokeball_damage", damage);

        event.setCanceled(true);

        Level level = event.getLevel();
        level.addFreshEntity(pokeBall);
    }

    @SubscribeEvent
    public static void giveShotPokeballsDamage(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof EmptyPokeBallEntity pokeBallEntity)) return;
        if (!pokeBallEntity.getPersistentData().contains("create_encapsulated:shot_from_cannon")) return;
        if (!pokeBallEntity.getPersistentData().contains("create_encapsulated:pokeball_damage")) return;

        if (!(event.getRayTraceResult() instanceof EntityHitResult entityHit)) return;
        if (pokeBallEntity.level().isClientSide) return;

        Entity target = entityHit.getEntity();
        if (!(target instanceof LivingEntity) || target instanceof PokemonEntity) return;

        float damage = pokeBallEntity.getPersistentData().getFloat("create_encapsulated:pokeball_damage");
        target.hurt(target.damageSources().thrown(pokeBallEntity, pokeBallEntity.getOwner()), damage);
    }
}
