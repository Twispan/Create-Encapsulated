package com.twispan.create_encapsulated.registries.blocks;

import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.block.dynamo_podium.DynamoPodiumBlock;
import com.twispan.create_encapsulated.block.morpeko_wheel.MorpekoWheelBlock;
import com.twispan.create_encapsulated.block.slugma_burner.SlugmaBurnerBlock;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(CreateEncapsulated.MODID);

    public static DeferredBlock<Block> SLUGMA_BURNER =
            BLOCKS.register("slugma_burner", () -> new SlugmaBurnerBlock(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.METAL)
                            .destroyTime(3.0F)
                            .lightLevel(SlugmaBurnerBlock::getLight)
            ));

    public static DeferredBlock<Block> DYNAMO_PODIUM =
            BLOCKS.register("dynamo_podium", () -> new DynamoPodiumBlock(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.METAL)
                            .destroyTime(3.0F)
                            .lightLevel(DynamoPodiumBlock::getLight)
            ));

    public static DeferredBlock<Block> MORPEKO_WHEEL =
            BLOCKS.register("morpeko_wheel", () -> new MorpekoWheelBlock(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.METAL)
                            .destroyTime(2.0F)
                            .noOcclusion()
            ));

    // ==================================
    // ==         Origin Alloy         ==
    // ==================================
    public static final DeferredBlock<Block> ORIGIN_ALLOY_BLOCK =
            BLOCKS.register("origin_alloy_block", () -> new Block(
                    BlockBehaviour.Properties.of()
                            .destroyTime(4.0F)
                            .explosionResistance(6.0F)
                            .sound(SoundType.DEEPSLATE) // Perhaps we could even work on our own sounds for this?
                            .requiresCorrectToolForDrops()));

    // -- Polished variant --
    public static final DeferredBlock<Block> POLISHED_ORIGIN_ALLOY =
            BLOCKS.register("polished_origin_alloy", () -> new Block(
                    BlockBehaviour.Properties.of()
                            .destroyTime(4.0F)
                            .explosionResistance(6.0F)
                            .sound(SoundType.DEEPSLATE_TILES)
                            .requiresCorrectToolForDrops()));

    public static final DeferredBlock<StairBlock> POLISHED_ORIGIN_ALLOY_STAIRS =
            BLOCKS.register("polished_origin_alloy_stairs", () -> new StairBlock(
                    POLISHED_ORIGIN_ALLOY.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(POLISHED_ORIGIN_ALLOY.get())));

    public static final DeferredBlock<SlabBlock> POLISHED_ORIGIN_ALLOY_SLAB =
            BLOCKS.register("polished_origin_alloy_slab", () -> new SlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(POLISHED_ORIGIN_ALLOY.get())));

    public static final DeferredBlock<WallBlock> POLISHED_ORIGIN_ALLOY_WALL =
            BLOCKS.register("polished_origin_alloy_wall", () -> new WallBlock(
                    BlockBehaviour.Properties.ofFullCopy(POLISHED_ORIGIN_ALLOY.get())));

    // -- Brick variant --
    public static final DeferredBlock<Block> ORIGIN_ALLOY_BRICKS =
            BLOCKS.register("origin_alloy_bricks", () -> new Block(
                    BlockBehaviour.Properties.of()
                            .destroyTime(4.0F)
                            .explosionResistance(6.0F)
                            .sound(SoundType.DEEPSLATE_BRICKS)
                            .requiresCorrectToolForDrops()));

    public static final DeferredBlock<StairBlock> ORIGIN_ALLOY_BRICK_STAIRS =
            BLOCKS.register("origin_alloy_brick_stairs", () -> new StairBlock(
                    ORIGIN_ALLOY_BRICKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(ORIGIN_ALLOY_BRICKS.get())));

    public static final DeferredBlock<SlabBlock> ORIGIN_ALLOY_BRICK_SLAB =
            BLOCKS.register("origin_alloy_brick_slab", () -> new SlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(ORIGIN_ALLOY_BRICKS.get())));

    public static final DeferredBlock<WallBlock> ORIGIN_ALLOY_BRICK_WALL =
            BLOCKS.register("origin_alloy_brick_wall", () -> new WallBlock(
                    BlockBehaviour.Properties.ofFullCopy(ORIGIN_ALLOY_BRICKS.get())));

    // -- Chiseled variant --
    public static final DeferredBlock<RotatedPillarBlock> CHISELED_ORIGIN_ALLOY =
            BLOCKS.register("chiseled_origin_alloy", () -> new RotatedPillarBlock(
                    BlockBehaviour.Properties.ofFullCopy(ORIGIN_ALLOY_BRICKS.get())));


    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
