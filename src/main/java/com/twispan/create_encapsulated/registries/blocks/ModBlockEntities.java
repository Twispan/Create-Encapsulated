package com.twispan.create_encapsulated.registries.blocks;

import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.block.dynamo_podium.entity.DynamoPodiumBlockEntity;
import com.twispan.create_encapsulated.block.morpeko_wheel.entity.MorpekoWheelBlockEntity;
import com.twispan.create_encapsulated.block.slugma_burner.entity.SlugmaBurnerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateEncapsulated.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SlugmaBurnerBlockEntity>> SLUGMA_BURNER =
            BLOCK_ENTITIES.register("slugma_burner_be",
                    () -> BlockEntityType.Builder.of(
                            SlugmaBurnerBlockEntity::new,
                            ModBlocks.SLUGMA_BURNER.get()
                            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamoPodiumBlockEntity>> DYNAMO_PODIUM =
            BLOCK_ENTITIES.register("dynamo_podium_be",
                    () -> BlockEntityType.Builder.of(
                            DynamoPodiumBlockEntity::new,
                            ModBlocks.DYNAMO_PODIUM.get()
                    ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MorpekoWheelBlockEntity>> MORPEKO_WHEEL =
            BLOCK_ENTITIES.register("morpeko_wheel_be",
                    () -> BlockEntityType.Builder.of(
                            MorpekoWheelBlockEntity::new,
                            ModBlocks.MORPEKO_WHEEL.get()
                    ).build(null));
}
