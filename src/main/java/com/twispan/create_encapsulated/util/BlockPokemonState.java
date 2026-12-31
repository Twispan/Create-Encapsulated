package com.twispan.create_encapsulated.util;

import com.cobblemon.mod.common.api.scheduling.SchedulingTracker;
import com.cobblemon.mod.common.client.render.models.blockbench.PosableState;
import com.twispan.create_encapsulated.network.ClientTickState;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BlockPokemonState extends PosableState {
    public float totalPartialTicks = 0f;
    private long lastNanos = -1L;

    private final SchedulingTracker schedulingTracker = new SchedulingTracker();

    public BlockPokemonState() {
        this(-1, 0f);
    }

    public BlockPokemonState(int startAge, float startPartialTicks) {
        setAge(startAge >= 0 ? startAge : (int) (200F * Math.random()));
        setCurrentPartialTicks(startAge > 0 ? startPartialTicks : 0);
    }

    @Override
    public @Nullable Entity getEntity() {
        return null;
    }

    @Override
    public void updatePartialTicks(float partialTicks) {
        setCurrentPartialTicks(getCurrentPartialTicks() + partialTicks / 2);
        totalPartialTicks += partialTicks / 2;
    }

    public void advanceScaled(Level level) {
        long now = Util.getNanos();
        if (lastNanos < 0) { lastNanos = now; return; }
        float dt = (now - lastNanos) / 1.0E9f;
        lastNanos = now;
        if (dt > 0.25f) return;

        boolean inPonder = level instanceof PonderLevel;
        TickRateManager trm = level.tickRateManager();
        if (!inPonder && (Minecraft.getInstance().isPaused() || !trm.runsNormally())) return; // pause or /tick freeze

        float rate = inPonder ? 20f :
                ClientTickState.sprinting ? EffectiveTickRate.get(level) : trm.tickrate();
        float delta = dt * rate;
        totalPartialTicks += delta;
        float partial = getCurrentPartialTicks() + delta;
        int whole = (int) partial;
        setAge(getAge() + whole);
        setCurrentPartialTicks(partial - whole);
    }

    public void advanceScaled(Level level, float speed) {
        long now = Util.getNanos();
        if (lastNanos < 0) { lastNanos = now; return; }
        float dt = (now - lastNanos) / 1.0E9f;
        lastNanos = now;
        if (dt > 0.25f) return;

        boolean inPonder = level instanceof PonderLevel;
        TickRateManager trm = level.tickRateManager();
        if (!inPonder && (Minecraft.getInstance().isPaused() || !trm.runsNormally())) return; // pause or /tick freeze

        float rate = inPonder ? 20f :
                ClientTickState.sprinting ? EffectiveTickRate.get(level) : trm.tickrate();
        float delta = dt * rate * speed;
        totalPartialTicks += delta;
        float partial = getCurrentPartialTicks() + delta;
        int whole = (int) partial;
        setAge(getAge() + whole);
        setCurrentPartialTicks(partial - whole);
    }

    @Override
    public @NotNull SchedulingTracker getSchedulingTracker() {
        return schedulingTracker;
    }

    public static final class EffectiveTickRate {
        private static long lastGameTime = -1L;
        private static long lastNanos;
        private static float rate = 20f;

        public static float get(Level level) {
            long now = Util.getNanos();
            long gt = level.getGameTime();
            if (lastGameTime < 0) { lastGameTime = gt; lastNanos = now; return rate; }

            long dtNanos = now - lastNanos;
            if (dtNanos >= 1_000_000_000L) {              // re-measure once per second
                float measured = (gt - lastGameTime) / (dtNanos / 1.0E9f);
                rate = Mth.clamp(measured, 0f, 2000f);
                lastGameTime = gt;
                lastNanos = now;
            }
            return rate;
        }
    }
}
