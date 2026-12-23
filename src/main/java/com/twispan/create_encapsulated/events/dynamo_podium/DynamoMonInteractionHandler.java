package com.twispan.create_encapsulated.events.dynamo_podium;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.mark.Mark;
import com.cobblemon.mod.common.api.mark.Marks;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.api.storage.pc.PCStore;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.net.messages.client.effect.SpawnSnowstormParticlePacket;
import com.cobblemon.mod.common.net.serverhandling.storage.SendOutPokemonHandler;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.advancements.podium.PodiumHooks;
import com.twispan.create_encapsulated.block.dynamo_podium.DynamoPodiumBlock;
import com.twispan.create_encapsulated.block.dynamo_podium.entity.DynamoPodiumBlockEntity;
import com.twispan.create_encapsulated.util.dynamo_podium.DynamoPodiumHelperServer;
import io.netty.buffer.ByteBuf;
import kotlin.Unit;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = CreateEncapsulated.MODID)
public class DynamoMonInteractionHandler {

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                HandlePodiumMon.TYPE,
                HandlePodiumMon.STREAM_CODEC,
                (((handlePodiumMon, payload) ->
                        DynamoMonInteractionHandler.handleHotkey(
                                (ServerPlayer) payload.player(), handlePodiumMon.pos(), handlePodiumMon.slot()))));
    }

    private static void handleHotkey(ServerPlayer player, BlockPos pos, int slot) {
        if (player == null || pos == null) return;
        if (!player.canInteractWithBlock(pos, 1.0)) return;
        ServerLevel level = player.serverLevel();
        if (!level.isLoaded(pos)) return;

        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof DynamoPodiumBlock) {
            if (DynamoPodiumBlock.getStateOf(state) != DynamoPodiumBlock.DynamoPodiumState.EMPTY) {
                retrieveMon(player, pos);
            } else {
                storeMon(player, pos, slot);
            }
        }
    }

    private static void retrieveMon(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.serverLevel();
        BlockState state = level.getBlockState(pos);
        if (!(level.getBlockEntity(pos) instanceof DynamoPodiumBlockEntity podium)) return;
        if (!player.getUUID().equals(podium.getOwnerUUID())) return;

        Pokemon pokemon = podium.getPokemon();
        if (pokemon == null) return;

        PlayerPartyStore partyStore = Cobblemon.INSTANCE.getStorage().getParty(player);
        PCStore pcStore = Cobblemon.INSTANCE.getStorage().getPC(player);

        if (!level.setBlock(pos, state.setValue(DynamoPodiumBlock.STATE,
                DynamoPodiumBlock.DynamoPodiumState.EMPTY), 3)) return;
        podium.setPokemon(null);
        podium.notifyUpdate();

        if (!(partyStore.add(pokemon) || pcStore.add(pokemon))) {
            level.setBlock(pos, state, 3);
            podium.setPokemon(pokemon);
            podium.notifyUpdate();
            player.displayClientMessage(Component.literal("Your Party and PC are full!"), true);
            player.playSound(SoundEvents.NOTE_BLOCK_HARP.value(), 1.0f, 0.5f);
            return;
        }

        podium.stopGenerating();

        Vec3 spawnPos = Vec3.atBottomCenterOf(pos).add(0, 0.4375, 0);
        float yaw = podium.getBodyAngle().getValue();
        PokemonEntity entity = pokemon.sendOut(level, spawnPos, null, e -> {
            e.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            e.noPhysics = true;
            e.setNoAi(true);
            e.setInvulnerable(true);
            e.setYRot(yaw);
            e.setYBodyRot(yaw);
            e.setYHeadRot(yaw);
            return Unit.INSTANCE;
        });

        if (entity != null) {
            entity.recallWithAnimation();
        } else {
            pokemon.recall();
        }
    }

    private static void storeMon(ServerPlayer player, BlockPos pos, int slot) {
        ServerLevel level = player.serverLevel();

        BlockState state = level.getBlockState(pos);
        if (!state.hasProperty(DynamoPodiumBlock.STATE) ||
                state.getValue(DynamoPodiumBlock.STATE) != DynamoPodiumBlock.DynamoPodiumState.EMPTY) return;

        PlayerPartyStore partyStore = Cobblemon.INSTANCE.getStorage().getParty(player.getUUID(), level.registryAccess());
        if (slot < 0 || slot >= 6) return;
        Pokemon pokemon = partyStore.get(slot);
        if (pokemon == null || !DynamoPodiumHelperServer.isValidMon(pokemon)) return;
        if (pokemon.getEntity() != null) return;

        if (pokemon.isAlpha()) {
            player.playSound(SoundEvents.NOTE_BLOCK_HARP.value(), 1.0f, 0.5f);
            player.displayClientMessage(Component.literal("This Pokémon is too big to fit inside!"), true);
            return;
        }

        Vec3 effectPos = Vec3.atBottomCenterOf(pos).add(0, 0.15, 0);

        final boolean[] placed = { false };

        pokemon.sendOutWithAnimation(player, level, effectPos, null, false, null, e -> {
            e.setPos(effectPos.x, effectPos.y, effectPos.z);
            e.noPhysics = true;
            e.setNoGravity(true);
            e.setNoAi(true);
            e.setInvulnerable(true);
            e.hideNameRendering();
            e.setSilent(true);
            e.after(SendOutPokemonHandler.THROW_DURATION, () -> {
                placed[0] = placeDynamoPodium(player, level, pos, pokemon);
                PodiumHooks.onPokemonStore(player, level, pos, pokemon);
                return Unit.INSTANCE;
            });
            e.after(SendOutPokemonHandler.SEND_OUT_DURATION - 0.001f, () -> {
                if (pokemon.getShiny()) {
                    Vec3 ringPos = Vec3.atBottomCenterOf(pos).add(0, 0.6, 0);
                    new SpawnSnowstormParticlePacket(
                            ResourceLocation.fromNamespaceAndPath("cobblemon", "shiny_ring"),
                            ringPos
                    ).sendToPlayersAround(ringPos.x, ringPos.y, ringPos.z,
                            64.0, level.dimension(), p -> false
                    );}
                return Unit.INSTANCE;
            });
            e.after(SendOutPokemonHandler.SEND_OUT_DURATION, () -> {
                finishStore(player, level, pokemon, e, placed[0]);
                return Unit.INSTANCE;
            });
            return Unit.INSTANCE;
        });
    }

    private static boolean placeDynamoPodium(ServerPlayer player, ServerLevel level, BlockPos pos, Pokemon pokemon) {
        BlockState current = level.getBlockState(pos);
        if (!(current.getBlock() instanceof DynamoPodiumBlock)
                || DynamoPodiumBlock.getStateOf(current) != DynamoPodiumBlock.DynamoPodiumState.EMPTY) return false;
        if (!(level.getBlockEntity(pos) instanceof DynamoPodiumBlockEntity podium)) return false;
        if (!level.setBlock(pos, current.setValue(DynamoPodiumBlock.STATE,
                DynamoPodiumBlock.DynamoPodiumState.IDLE), 3)) return false;

        applyMark(pokemon);
        podium.setPokemon(pokemon);
        podium.setOwner(player.getUUID(), player.getGameProfile().getName());
        podium.notifyUpdate();
        return true;
    }

    private static void finishStore(ServerPlayer player, ServerLevel level,
                                    Pokemon pokemon, PokemonEntity entity, boolean placed) {
        if (!entity.isRemoved()) pokemon.recall();
        if (!placed) return;
        Cobblemon.INSTANCE.getStorage().getParty(player.getUUID(), level.registryAccess()).remove(pokemon);
    }

    private static void applyMark(Pokemon pokemon) {
        Mark mark = Marks.getByIdentifier(ResourceLocation.fromNamespaceAndPath(
                CreateEncapsulated.MODID, "mark_mitochondriac"));
        if (mark == null) return;
        pokemon.exchangeMark(mark, true);
    }

    public record HandlePodiumMon(BlockPos pos, int slot) implements CustomPacketPayload {
        public static final Type<HandlePodiumMon> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(CreateEncapsulated.MODID, "handle_podium_mon"));

        public static final StreamCodec<ByteBuf, HandlePodiumMon> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, HandlePodiumMon::pos,
                ByteBufCodecs.INT, HandlePodiumMon::slot,
                HandlePodiumMon::new
        );

        @Override
        public @NotNull Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}
