package com.twispan.create_encapsulated.block.morpeko_wheel.entity;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.berry.Berry;
import com.cobblemon.mod.common.api.cooking.Flavour;
import com.cobblemon.mod.common.item.berry.BerryItem;
import com.cobblemon.mod.common.item.interactive.CandyItem;
import com.cobblemon.mod.common.pokeball.PokeBall;
import com.cobblemon.mod.common.pokemon.Nature;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.block.morpeko_wheel.MorpekoWheelBlock;
import com.twispan.create_encapsulated.registries.blocks.ModBlockEntities;
import com.twispan.create_encapsulated.util.BerryHelper;
import com.twispan.create_encapsulated.util.BlockPokemonState;
import com.twispan.create_encapsulated.util.dynamo_podium.DynamoPodiumHelperServer;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;
import java.util.*;

public class MorpekoWheelBlockEntity extends GeneratingKineticBlockEntity {
    public BlockPokemonState bps;

    protected LerpedFloat bodyAngle;
    protected LerpedFloat headAngle;

    private Pokemon pokemon;

    private UUID ownerUUID;
    private String ownerName;

    private int boostTicks;
    private long boostEnd;
    protected float stressGenerated;
    protected float rpmGenerated;
    protected boolean reversed;

    private static final int MIN_MAX_TICKS = 12000; // 10m
    private static final int LV25_MAX_TICKS = 18000; // 15m
    private static final int LV50_MAX_TICKS = 24000; // 20m
    private static final int MAX_MAX_TICKS = 36000; // 30m

    private static final int PREFERRED_TICKS = 6000; // 5m
    private static final int NEUTRAL_TICKS = 3000; // 2m30s
    private static final int DISLIKED_TICKS = 1500; // 1m15s

    private static final float GENERATED_SU = 512f;

    private static final float PREFERRED_RPM = 64f;
    private static final float NEUTRAL_RPM = 32f;
    private static final float DISLIKED_RPM = 16f;

    public MorpekoWheelBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
        bps = new BlockPokemonState();
        bodyAngle = LerpedFloat.angular();
        bodyAngle.startWithValue((AngleHelper.horizontalAngle(state.getOptionalValue(MorpekoWheelBlock.FACING)
                .orElse(Direction.SOUTH)) + 180) % 360);

        headAngle = LerpedFloat.angular();
        headAngle.startWithValue((AngleHelper.horizontalAngle(state.getOptionalValue(MorpekoWheelBlock.FACING)
                .orElse(Direction.SOUTH)) + 180) % 360);
    }

    public MorpekoWheelBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.MORPEKO_WHEEL.get(), pos, state);
    }

    @Nullable
    private RegistryAccess registryAccess(HolderLookup.Provider registries) {
        if (registries instanceof RegistryAccess access) return access;
        return level != null ? level.registryAccess() : null;
    }

    public static ServerPlayer getPlayerByUUID(UUID ownerUUID) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return (server == null || ownerUUID == null) ? null : server.getPlayerList().getPlayer(ownerUUID);
    }

    public @Nullable Pokemon getPokemon() {
        if (pokemon == null && level != null && !level.isClientSide
                && !isRemoved() && getStateFromBlock() != MorpekoWheelBlock.MorpekoWheelState.EMPTY) {
            level.setBlock(worldPosition,
                    getBlockState().setValue(MorpekoWheelBlock.STATE, MorpekoWheelBlock.MorpekoWheelState.EMPTY), 3);
            CreateEncapsulated.LOGGER.error("An error has occurred in getting the Pokémon's data, please report this to the developers of the mod.");
            stopGenerating();
        }
        return pokemon;
    }

    public static @Nullable Pokemon readPokemon(CompoundTag nbt, RegistryAccess registryAccess) {
        if (!nbt.contains("pokemon", Tag.TAG_COMPOUND)) return null;
        try {
            return Pokemon.Companion.loadFromNBT(registryAccess, nbt.getCompound("pokemon"));
        } catch (Exception ignored) {
            return null;
        }
    }

    public UUID getOwnerUUID() { return ownerUUID; }
    public String getOwnerName() { return ownerName; }
    public LerpedFloat getBodyAngle() { return bodyAngle; }
    public LerpedFloat getHeadAngle() { return headAngle; }
    public int getRemainingTicks() {
        if (level == null || boostEnd == 0) return 0;
        return (int) Math.max(0, boostEnd - level.getGameTime());
    }
    @Override
    public float getGeneratedSpeed() { return getRemainingTicks() > 0 ? (reversed ? -rpmGenerated : rpmGenerated) : 0; }

    public void setOwner(UUID ownerUUID, String ownerName) {
        this.ownerUUID = ownerUUID;
        this.ownerName = ownerName;
    }
    public void setPokemon(Pokemon pokemon) { this.pokemon = pokemon; }
    public void stopGenerating() {
        boostEnd = 0;
        stressGenerated = 0;
        updateGeneratedRotation();
        setChanged();
        sendData();
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide && boostEnd != 0 && level.getGameTime() >= boostEnd) {
            stopGenerating();
            syncWheelState();
        }
        if (level != null && level.isClientSide) {
            tickBodyAnim();
        }
        super.tick();
    }

    private void tickBodyAnim() {
        MorpekoWheelBlock.MorpekoWheelState state = getStateFromBlock();
        if (state == MorpekoWheelBlock.MorpekoWheelState.EMPTY) return;
        boolean running = state == MorpekoWheelBlock.MorpekoWheelState.RUNNING && getSpeed() != 0;

        headAngle.chase(running ? runTarget(headAngle) : lookAtTarget(headAngle), 0.25f,
                LerpedFloat.Chaser.exp(15));
        headAngle.tickChaser();
        bodyAngle.chase(running ? runTarget(bodyAngle) : lookAtTarget(bodyAngle), 0.25f,
                LerpedFloat.Chaser.exp(15));
        bodyAngle.tickChaser();
    }

    private float runTarget(LerpedFloat angle) {
        Direction facing = getBlockState().getValue(MorpekoWheelBlock.FACING);
        float target = facing.getAxis() == Direction.Axis.X ? 180 : 90;
        if (getSpeed() < 0) target += 180;
        return angle.getValue() + AngleHelper.getShortestAngleDiff(angle.getValue(), target);
    }

    private static final double LOOK_RANGE = 10.0; // Look range in blocks
    private static final float MAX_LOOK_ANGLE = 75f; // Max look angle (so it doesn't see you behind the wheel)

    private float lookAtTarget(LerpedFloat lerpedFloat) {
        Direction facing = getBlockState()
                .getOptionalValue(MorpekoWheelBlock.FACING)
                .orElse(Direction.SOUTH);

        float front = AngleHelper.horizontalAngle(facing.getOpposite());
        float target = front;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && !player.isInvisible()) {
            double cx = getBlockPos().getX() + 0.5;
            double cy = getBlockPos().getY() + 0.5;
            double cz = getBlockPos().getZ() + 0.5;

            double x = player.getX();
            double z = player.getZ();
            double distSqr = player.distanceToSqr(cx, cy, cz);
            if (isVirtual()) {
                x = -4;
                z = -10;
                distSqr = 0;
            }

            if (distSqr <= LOOK_RANGE * LOOK_RANGE) {
                float toPlayer = AngleHelper.deg(-Mth.atan2(z - cz, x -cx)) - 90;

                float offset = Mth.wrapDegrees(toPlayer - front);
                if (Math.abs(offset) <= MAX_LOOK_ANGLE) {
                    target = toPlayer;
                }
            }
        }
        return lerpedFloat.getValue() + AngleHelper.getShortestAngleDiff(lerpedFloat.getValue(), target);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);

        RegistryAccess registryAccess = registryAccess(registries);
        if (registryAccess != null) {
            Pokemon loaded = readPokemon(tag, registryAccess);
            if (loaded != null) pokemon = loaded;
        }
        if (tag.hasUUID("owner")) {
            ownerUUID = tag.getUUID("owner");
            ownerName = tag.getString("owner_name");
        } else {
            ownerUUID = null;
            ownerName = null;
        }
        boostTicks = tag.getInt("boost_ticks");
        boostEnd = tag.getLong("boost_end");
        stressGenerated = tag.getFloat("stress");
        rpmGenerated = tag.getFloat("rpm");
        reversed = tag.getBoolean("reversed");
    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        RegistryAccess registryAccess = registryAccess(registries);
        if (registryAccess != null && pokemon != null) {
            DynamoPodiumHelperServer.savePokemon(tag, registryAccess, this.pokemon);
        }
        if (ownerUUID != null && ownerName != null) {
            tag.putUUID("owner", ownerUUID);
            tag.putString("owner_name", ownerName);
        }
        tag.putInt("boost_ticks", boostTicks);
        tag.putLong("boost_end", boostEnd);
        tag.putFloat("stress", stressGenerated);
        tag.putFloat("rpm", rpmGenerated);
        tag.putBoolean("reversed", reversed);
    }

    public boolean tryFeedBerry(ItemStack stack, boolean simulate) {
        if (getStateFromBlock() == MorpekoWheelBlock.MorpekoWheelState.EMPTY) return false;
        if (level == null || level.isClientSide) return false;
        if (!(stack.getItem() instanceof BerryItem berryItem)) return false;

        Pokemon p = getPokemon();
        Berry berry = berryItem.berry();
        int maxTicks;
        if (p == null || berry == null) return false;
        if (p.getLevel() < 25) {
            maxTicks = MIN_MAX_TICKS;
        } else if (p.getLevel() < 50) {
            maxTicks = LV25_MAX_TICKS;
        } else if (p.getLevel() < 100) {
            maxTicks = LV50_MAX_TICKS;
        } else {
            maxTicks = MAX_MAX_TICKS;
        }

        boolean likes = BerryHelper.likesBerry(berry, p.getNature());
        boolean dislikes = BerryHelper.dislikesBerry(berry, p.getNature());

        int ticks;
        float su;
        float rpm;
        float pitch;
        if (likes && !dislikes) {
            ticks = PREFERRED_TICKS;
            rpm = PREFERRED_RPM;
            pitch = 1.2f;
        } else if (!likes && dislikes) {
            ticks = DISLIKED_TICKS;
            rpm = DISLIKED_RPM;
            pitch = 0.8f;
        } else {
            ticks = NEUTRAL_TICKS;
            rpm = NEUTRAL_RPM;
            pitch = 1f;
        }
        su = GENERATED_SU;

        int remainingTicks = getRemainingTicks();
        if (remainingTicks > 0 && su < stressGenerated) return false;
        if (su > stressGenerated) remainingTicks = 0;
        if (ticks > maxTicks - remainingTicks) return false;
        if (simulate) return true;
        if (getTheoreticalSpeed() != 0) reversed = getTheoreticalSpeed() < 0;

        stressGenerated = su;
        boostEnd = level.getGameTime() + remainingTicks + ticks;
        rpmGenerated = rpm;
        playFeedAndCrySounds(p, pitch);

        syncWheelState();
        updateGeneratedRotation();
        setChanged();
        sendData();

        return true;
    }

    public boolean tryFeedXPCandy(ServerPlayer player, ItemStack stack) {
        if (getStateFromBlock() == MorpekoWheelBlock.MorpekoWheelState.EMPTY) return false;
        if (!(stack.getItem() instanceof CandyItem candyItem)) return false;
        if (level == null || level.isClientSide) return false;
        if (!player.getUUID().equals(ownerUUID)) return false;

        Pokemon p = getPokemon();
        if (p == null) return false;

        var result = candyItem.applyToPokemon(player, stack, p);
        if (result == null || !result.getResult().consumesAction()) return false;

        setChanged();
        sendData();
        return true;
    }

    private void playFeedAndCrySounds(Pokemon p, float pitch) {
        if (level == null || level.isClientSide) return;

        level.playSound(null, worldPosition, SoundEvents.GENERIC_EAT, SoundSource.BLOCKS, 0.8f, 1.0f);

        ResourceLocation speciesId = p.getSpecies().getResourceIdentifier();
        ResourceLocation cryId = ResourceLocation.fromNamespaceAndPath(
                speciesId.getNamespace(), "pokemon." + speciesId.getPath() + ".cry");

        SoundEvent cry = SoundEvent.createVariableRangeEvent(cryId);
        level.playSound(null, worldPosition, cry, SoundSource.NEUTRAL, 1.0f, pitch);
    }

    private void syncWheelState() {
        if (isRemoved()) return;
        if (level == null || level.isClientSide) return;
        BlockState bs = getBlockState();
        if (MorpekoWheelBlock.getStateOf(bs) == MorpekoWheelBlock.MorpekoWheelState.EMPTY) return;
        MorpekoWheelBlock.MorpekoWheelState wanted = computeWheelState();
        if (MorpekoWheelBlock.getStateOf(bs) != wanted) {
            level.setBlock(worldPosition, bs.setValue(MorpekoWheelBlock.STATE, wanted), 3);
        }
    }

    private MorpekoWheelBlock.MorpekoWheelState computeWheelState() {
        if (getRemainingTicks() <= 0) return MorpekoWheelBlock.MorpekoWheelState.IDLE;
        return MorpekoWheelBlock.MorpekoWheelState.RUNNING;
    }

    public MorpekoWheelBlock.MorpekoWheelState getStateFromBlock() {
        return MorpekoWheelBlock.getStateOf(getBlockState());
    }

    public boolean toggleReversed() {
        if (hasNetwork() && getGeneratedSpeed() != 0) {
            if (wouldReverse()) return false;
        }

        reversed = !reversed;
        updateGeneratedRotation();
        setChanged();
        sendData();
        return true;
    }

    private boolean wouldReverse() {
        for (KineticBlockEntity source : getOrCreateNetwork().sources.keySet()) {
            if (source == this) continue;
            if (source.getGeneratedSpeed() == 0) continue;
            if (Math.signum(source.getGeneratedSpeed()) == Math.signum(source.getTheoreticalSpeed())) return true;
        }
        return false;
    }

    public void returnToOwner() {
        if (level == null || level.isClientSide || ownerUUID == null || pokemon == null) return;

        Pokemon p = pokemon;
        RegistryAccess registryAccess = level.registryAccess();
        var storage = Cobblemon.INSTANCE.getStorage();

        boolean toParty = storage.getParty(ownerUUID, registryAccess).add(p);
        boolean toPc = !toParty && storage.getPC(ownerUUID, registryAccess).add(p);
        if (!toParty && !toPc) return;

        pokemon = null;

        if (toPc) {
            ServerPlayer owner = getPlayerByUUID(ownerUUID);
            if (owner != null) {
                owner.displayClientMessage(
                        Component.literal("Your party is full! The Pokémon has been sent to your PC."),
                        true);
            }
        }
    }

    public boolean canReturnPokemon() {
        if (level == null || level.isClientSide || ownerUUID == null || pokemon == null) return true;

        RegistryAccess registryAccess = level.registryAccess();
        var storage = Cobblemon.INSTANCE.getStorage();

        return storage.getParty(ownerUUID, registryAccess).getFirstAvailablePosition() != null
                || storage.getPC(ownerUUID, registryAccess).getFirstAvailablePosition() != null;
    }

    @Override
    public float calculateAddedStressCapacity() {
        float speed = Mth.abs(getGeneratedSpeed());
        lastCapacityProvided = speed == 0 ? 0 : stressGenerated / speed;
        return lastCapacityProvided;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        Pokemon p = getPokemon();
        if (p == null || getStateFromBlock() == MorpekoWheelBlock.MorpekoWheelState.EMPTY) return false;

        MutableComponent nickname = p.getNickname();
        String speciesName = p.getSpecies().getName();
        int pLevel = p.getLevel();
        boolean hasNickname = nickname != null;

        Nature nature = p.getNature();
        Flavour liked = BerryHelper.getLikedFlavour(nature);
        Flavour disliked = BerryHelper.getDislikedFlavour(nature);

        String fallback = "MissingNo.";

        if (hasNickname) {
            CreateLang.builder().add(nickname.copy()).text(0xAAAAAA, " ("+speciesName+")").forGoggles(tooltip);
        } else {
            CreateLang.builder().text(speciesName).forGoggles(tooltip);
        }
        if (!isTraded(pokemon)) {
            if (ownerName != null && !ownerName.isEmpty()) CreateLang.builder().text(0xAAAAAA, "OT: ")
                    .text(0xFFFFFF, ownerName).forGoggles(tooltip);
            else CreateLang.builder().text(0xAAAAAA, "OT: ")
                    .text(0xFFFFFF, fallback).forGoggles(tooltip);
        } else {
            if (ownerName != null && !ownerName.isEmpty()) CreateLang.builder().text(0xAAAAAA, "Owner: ")
                    .text(0xFFFFFF, ownerName).forGoggles(tooltip);
            else CreateLang.builder().text(0xAAAAAA, "Owner: ")
                    .text(0xFFFFFF, fallback).forGoggles(tooltip);
            if (pokemon.getOriginalTrainerName() != null && !pokemon.getOriginalTrainerName().isEmpty())
                CreateLang.builder().text(0xAAAAAA, "OT: ")
                        .text(0xFFFFFF, pokemon.getOriginalTrainerName()).forGoggles(tooltip);
            else CreateLang.builder().text(0xAAAAAA, "OT: ")
                    .text(0xFFFFFF, fallback).forGoggles(tooltip);
        }
        CreateLang.builder().text("Lv. ").text(String.valueOf(pLevel)).forGoggles(tooltip);
        CreateLang.builder().text(0xAAAAAA, "Nature: ")
                .add(Component.translatable(nature.getDisplayName()).withColor(0xFFFFFF))
                .forGoggles(tooltip);

        if (liked != null && disliked != null) {
            CreateLang.builder().text(0xAAAAAA, "Likes: ")
                    .add(BerryHelper.flavourComponent(liked)).forGoggles(tooltip);
            CreateLang.builder().text(0xAAAAAA, "Dislikes: ")
                    .add(BerryHelper.flavourComponent(disliked)).forGoggles(tooltip);
        }

        int remaining = getRemainingTicks();

        List<Component> kinetic = new ArrayList<>();
        super.addToGoggleTooltip(kinetic, isPlayerSneaking);

        if (!kinetic.isEmpty() || remaining > 0) {
            CreateLang.builder().space().forGoggles(tooltip);
            tooltip.addAll(kinetic);
        }

        if (remaining > 0 && level != null) {
            float tps = level.tickRateManager().tickrate();
            int totalSeconds = (int) Math.ceil(remaining / tps);
            String time = String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
            CreateLang.builder().text(0xAAAAAA, " Time left: ").text(time).forGoggles(tooltip);
        }
        return true;
    }

    private boolean isTraded(Pokemon pokemon) {
        String currentOwner = getOwnerName();
        String OT = pokemon.getOriginalTrainerName();
        if (currentOwner == null || OT == null) return false;
        return !OT.equals(currentOwner);
    }

    @Override
    public ItemStack getIcon(boolean isPlayerSneaking) {
        Pokemon p = getPokemon();
        if (p == null) return ItemStack.EMPTY;
        PokeBall caughtBall = p.getCaughtBall();
        return caughtBall.stack(1);
    }
}
