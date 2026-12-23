package com.twispan.create_encapsulated.extras.lin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.registries.ModSounds;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;

public class LinOverlay {
    private static int ticksRemaining;
    private static final int DURATION = 60;
    private static final float FADE_IN_TICKS = 10f;
    private static final float FADE_OUT_TICKS = 20f;

    public static void start() {
        ticksRemaining = DURATION;
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        if (ticksRemaining <= 0) return;
        float timeLeft = ticksRemaining - delta.getGameTimeDeltaPartialTick(false);
        float elapsed = DURATION - timeLeft;
        float alpha = Math.clamp(Math.min(elapsed / FADE_IN_TICKS, timeLeft / FADE_OUT_TICKS), 0, 1);
        int width = 128;
        int height = 128;

        RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, alpha);
        g.blit(ResourceLocation.fromNamespaceAndPath(CreateEncapsulated.MODID, "textures/gui/lin.png"),
                (g.guiWidth() - width) / 2, (g.guiHeight() - height) / 2, 0, 0,
                width, height, width, height);
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    public static void tick() {
        if (ticksRemaining <= 0) return;
        ticksRemaining--;

        if (DURATION - ticksRemaining == FADE_IN_TICKS) {
            Minecraft.getInstance().getSoundManager()
                    .play(SimpleSoundInstance.forUI(ModSounds.STUPID_APPLE.get(), 1f));
        }
    }
}
