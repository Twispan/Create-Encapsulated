package com.twispan.create_encapsulated.registries;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.plugins.ponder.ModScenes;
import com.twispan.create_encapsulated.registries.blocks.ModBlocks;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class ModPonders implements PonderPlugin {
    @Override
    public @NotNull String getModId() {
        return CreateEncapsulated.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(ModBlocks.SLUGMA_BURNER.getId())
                .addStoryBoard("slugma_burner", ModScenes::slugma_burner);
        helper.forComponents(ModBlocks.DYNAMO_PODIUM.getId())
                .addStoryBoard("dynamo_podium", ModScenes::dynamo_podium);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.addToTag(AllCreatePonderTags.KINETIC_SOURCES)
                .add(ModBlocks.DYNAMO_PODIUM.getId());
        helper.addToTag(AllCreatePonderTags.ARM_TARGETS)
                .add(ModBlocks.DYNAMO_PODIUM.getId());

        helper.addToTag(AllCreatePonderTags.ARM_TARGETS)
                .add(ModBlocks.SLUGMA_BURNER.getId());
    }
}
