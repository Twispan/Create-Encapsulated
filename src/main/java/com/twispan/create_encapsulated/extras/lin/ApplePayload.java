package com.twispan.create_encapsulated.extras.lin;

import com.twispan.create_encapsulated.CreateEncapsulated;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record ApplePayload() implements CustomPacketPayload {
    public static final ApplePayload INSTANCE = new ApplePayload();

    public static final Type<ApplePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateEncapsulated.MODID, "apple")
    );

    public static final StreamCodec<ByteBuf, ApplePayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
