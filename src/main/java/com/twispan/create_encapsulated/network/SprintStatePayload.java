package com.twispan.create_encapsulated.network;

import com.twispan.create_encapsulated.CreateEncapsulated;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record SprintStatePayload(boolean sprinting) implements CustomPacketPayload {
    public static final Type<SprintStatePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateEncapsulated.MODID, "sprint_state"));

    public static final StreamCodec<ByteBuf, SprintStatePayload> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(SprintStatePayload::new, SprintStatePayload::sprinting);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() { return TYPE; }
}