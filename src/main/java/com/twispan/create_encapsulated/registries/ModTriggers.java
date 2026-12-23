package com.twispan.create_encapsulated.registries;

import com.twispan.create_encapsulated.CreateEncapsulated;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModTriggers {
    public static DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(BuiltInRegistries.TRIGGER_TYPES, CreateEncapsulated.MODID);

    public static final Supplier<PlayerTrigger> STORE_MON_IN_PODIUM = register("store_mon_in_podium");
    public static final Supplier<PlayerTrigger> FEED_PREFERRED_BERRY = register("feed_preferred_berry");
    public static final Supplier<PlayerTrigger> STORE_SLUGMA = register("store_slugma");
    public static final Supplier<PlayerTrigger> FEED_MAX_LEVEL_SLUGMA_LAVA = register("feed_max_level_slugma_lava");
    public static final Supplier<PlayerTrigger> FEED_SLUGMA_BLAZE_CAKE = register("feed_slugma_blaze_cake");
    public static final Supplier<PlayerTrigger> PUMP_FROM_SACCHARINE_LEAF = register("pump_from_saccharine_leaf");
    public static final Supplier<PlayerTrigger> CAPTURE_MON_WITH_CANNON = register("capture_mon_with_cannon");

    private static Supplier<PlayerTrigger> register(String name) {
        return TRIGGERS.register(name, PlayerTrigger::new);
    }
}
