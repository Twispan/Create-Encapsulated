package com.twispan.create_encapsulated.events;

import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.keybind.CobblemonKeyBinds;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.block.dynamo_podium.DynamoPodiumBlock;
import com.twispan.create_encapsulated.block.morpeko_wheel.MorpekoWheelBlock;
import com.twispan.create_encapsulated.block.slugma_burner.SlugmaBurnerBlock;
import com.twispan.create_encapsulated.events.dynamo_podium.DynamoMonInteractionHandler;
import com.twispan.create_encapsulated.events.morpeko_wheel.MorpekoInteractionHandler;
import com.twispan.create_encapsulated.events.slugma_burner.SlugmaInteractionHandler;
import com.twispan.create_encapsulated.util.dynamo_podium.DynamoPodiumHelperServer;
import com.twispan.create_encapsulated.util.morpeko_wheel.MorpekoWheelHelperServer;
import com.twispan.create_encapsulated.util.slugma_burner.SlugmaBurnerHelperServer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;


@EventBusSubscriber(value = Dist.CLIENT, modid = CreateEncapsulated.MODID)
public class SendOutHotkeyOverride {

    public static volatile boolean suppressRelease = false;

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        handlePress(InputConstants.getKey(event.getKey(), event.getScanCode()), event.getAction());
    }

    @SubscribeEvent
    public static void onClick(InputEvent.MouseButton.Post event) {
        handlePress(InputConstants.Type.MOUSE.getOrCreate(event.getButton()), event.getAction());
    }

    private static void handlePress(InputConstants.Key key, int action) {
        Minecraft mc = Minecraft.getInstance();
        if (action != GLFW.GLFW_PRESS) return;
        if (mc.player == null || mc.level == null || mc.screen != null) return;
        if (!CobblemonKeyBinds.INSTANCE.getSEND_OUT_POKEMON().isActiveAndMatches(key)) return;

        suppressRelease = false;

        if (!(mc.hitResult instanceof BlockHitResult hitResult) || hitResult.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = hitResult.getBlockPos();
        BlockState state = mc.level.getBlockState(pos);

        boolean slugmaBurner = state.getBlock() instanceof SlugmaBurnerBlock;
        boolean emptyBurner = AllBlocks.BLAZE_BURNER.has(state);
        boolean podium = state.getBlock() instanceof DynamoPodiumBlock;
        boolean wheel = state.getBlock() instanceof MorpekoWheelBlock;
        if (!slugmaBurner && !emptyBurner && !podium && !wheel) return;

        int slot = CobblemonClient.INSTANCE.getStorage().getSelectedSlot();
        if (podium) {
            PacketDistributor.sendToServer(new DynamoMonInteractionHandler.HandlePodiumMon(pos, slot));
        } else if (wheel) {
            PacketDistributor.sendToServer(new MorpekoInteractionHandler.HandleMorpeko(pos, slot));
        } else {
            PacketDistributor.sendToServer(new SlugmaInteractionHandler.HandleSlugma(pos, slot));
        }

        Pokemon selected = CobblemonClient.INSTANCE.getStorage().getParty().get(slot);

        if (slugmaBurner) {
            suppressRelease = true;
        } else if (emptyBurner) {
            suppressRelease = state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == BlazeBurnerBlock.HeatLevel.NONE
                    && selected != null && SlugmaBurnerHelperServer.isSlugma(selected);
        } else if (wheel) {
            suppressRelease = MorpekoWheelBlock.getStateOf(state) != MorpekoWheelBlock.MorpekoWheelState.EMPTY
                    || (selected != null && MorpekoWheelHelperServer.isMorpeko(selected));
        } else {
            suppressRelease = DynamoPodiumBlock.getStateOf(state) != DynamoPodiumBlock.DynamoPodiumState.EMPTY
                    || (selected != null && DynamoPodiumHelperServer.isValidMon(selected));
        }
    }
}
