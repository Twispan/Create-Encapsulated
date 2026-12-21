package com.twispan.create_encapsulated.registries;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.compat.gilded_chests.GildedChestMountedStorageType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMountedStorageTypes {
    public static final DeferredRegister<MountedItemStorageType<?>> TYPES =
            DeferredRegister.create(CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE, CreateEncapsulated.MODID);

    public static final DeferredHolder<MountedItemStorageType<?>, GildedChestMountedStorageType> GILDED_CHEST =
            TYPES.register("gilded_chest", GildedChestMountedStorageType::new);
}
