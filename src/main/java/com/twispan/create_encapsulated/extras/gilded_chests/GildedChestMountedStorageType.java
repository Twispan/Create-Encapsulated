package com.twispan.create_encapsulated.extras.gilded_chests;

import com.simibubi.create.api.contraption.storage.item.simple.SimpleMountedStorage;
import com.simibubi.create.api.contraption.storage.item.simple.SimpleMountedStorageType;
import net.neoforged.neoforge.items.IItemHandler;

public class GildedChestMountedStorageType extends SimpleMountedStorageType<GildedChestMountedStorage> {
    public GildedChestMountedStorageType() {
        super(GildedChestMountedStorage.CODEC);
    }

    @Override
    protected SimpleMountedStorage createStorage(IItemHandler handler) {
        return new GildedChestMountedStorage(handler);
    }
}
