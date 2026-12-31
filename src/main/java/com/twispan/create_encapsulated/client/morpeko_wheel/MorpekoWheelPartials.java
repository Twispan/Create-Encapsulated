package com.twispan.create_encapsulated.client.morpeko_wheel;

import com.twispan.create_encapsulated.CreateEncapsulated;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

public class MorpekoWheelPartials {
    public static PartialModel MORPEKO_WHEEL = PartialModel.of(
            ResourceLocation.fromNamespaceAndPath(CreateEncapsulated.MODID,
                    "block/morpeko_wheel/morpeko_wheel")
    );

    public static void init() {}
}
