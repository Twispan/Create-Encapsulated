package com.twispan.create_encapsulated.client.dynamo_podium;

import com.twispan.create_encapsulated.CreateEncapsulated;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

public class DynamoPodiumPartials {
    public static final PartialModel PODIUM_SHAFT = PartialModel.of(
            ResourceLocation.fromNamespaceAndPath(CreateEncapsulated.MODID,
                    "block/dynamo_podium/shaft"));

    public static void init() {}
}
