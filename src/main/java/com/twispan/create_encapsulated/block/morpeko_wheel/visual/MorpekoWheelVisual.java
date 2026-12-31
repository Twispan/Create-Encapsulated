package com.twispan.create_encapsulated.block.morpeko_wheel.visual;

import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.twispan.create_encapsulated.block.morpeko_wheel.entity.MorpekoWheelBlockEntity;
import com.twispan.create_encapsulated.client.morpeko_wheel.MorpekoWheelPartials;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction;

public class MorpekoWheelVisual extends SingleAxisRotatingVisual<MorpekoWheelBlockEntity> {

    public MorpekoWheelVisual(VisualizationContext context, MorpekoWheelBlockEntity blockEntity,
                              float partialTick, Direction from) {
        super(context, blockEntity, partialTick, from, Models.partial(MorpekoWheelPartials.MORPEKO_WHEEL));
    }

    @Override
    public void update(float pt) {
        super.update(pt);
        removeOffset();
    }

    private void removeOffset() {
        rotatingModel.setRotationOffset(0);
        rotatingModel.setChanged();
    }
}
