package com.twispan.create_encapsulated.extras.gilded_chests;

import com.cobblemon.mod.common.CobblemonSounds;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.contraption.storage.item.simple.SimpleMountedStorage;
import com.twispan.create_encapsulated.registries.ModMountedStorageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;

public class GildedChestMountedStorage extends SimpleMountedStorage {
    public static final MapCodec<GildedChestMountedStorage> CODEC =
            SimpleMountedStorage.codec(GildedChestMountedStorage::new);

    public GildedChestMountedStorage(IItemHandler handler) {
        super(ModMountedStorageTypes.GILDED_CHEST.get(), handler);
    }

    @Override
    protected void playOpeningSound(ServerLevel level, Vec3 pos) {
        level.playSound(null, BlockPos.containing(pos),
                CobblemonSounds.GILDED_CHEST_OPEN, SoundSource.BLOCKS, 0.5f, 1f);
    }

    @Override
    protected void playClosingSound(ServerLevel level, Vec3 pos) {
        level.playSound(null, BlockPos.containing(pos),
                CobblemonSounds.GILDED_CHEST_CLOSE, SoundSource.BLOCKS, 0.5f, 1f);
    }
}
