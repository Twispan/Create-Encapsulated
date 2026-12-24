package com.twispan.create_encapsulated.block.dynamo_podium.entity;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.berry.Berry;
import com.cobblemon.mod.common.api.cooking.Flavour;
import com.cobblemon.mod.common.api.pokemon.experience.SidemodExperienceSource;
import com.cobblemon.mod.common.api.tags.CobblemonItemTags;
import com.cobblemon.mod.common.item.berry.BerryItem;
import com.cobblemon.mod.common.item.interactive.CandyItem;
import com.cobblemon.mod.common.net.messages.client.effect.SpawnSnowstormParticlePacket;
import com.cobblemon.mod.common.pokeball.PokeBall;
import com.cobblemon.mod.common.pokemon.Nature;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import com.twispan.create_encapsulated.CreateEncapsulated;
import com.twispan.create_encapsulated.advancements.podium.PodiumHooks;
import com.twispan.create_encapsulated.block.dynamo_podium.DynamoPodiumBlock;
import com.twispan.create_encapsulated.registries.blocks.ModBlockEntities;
import com.twispan.create_encapsulated.util.BerryHelper;
import com.twispan.create_encapsulated.util.dynamo_podium.DynamoPodiumHelperServer;
import com.twispan.create_encapsulated.util.BlockPokemonState;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import org.jetbrains.annotations.Nullable;

import java.util.*;

public class DynamoPodiumBlockEntity extends GeneratingKineticBlockEntity implements IHaveGoggleInformation {

    public BlockPokemonState blockState;

    protected LerpedFloat bodyAnimation;
    protected LerpedFloat bodyAngle;

    protected LerpedFloat headAnimation;
    protected LerpedFloat headAngle;

    private Set<String> renderAspects = new HashSet<>();

    private Pokemon pokemon;

    private UUID ownerUUID;
    private String ownerName;

    private int boostTicks;
    private long boostEnd;
    protected float stressGenerated;
    protected boolean reversed;

    private static final float GENERATED_RPM = 16f;

    private static final int MIN_MAX_TICKS = 12000; // 10m
    private static final int LV25_MAX_TICKS = 18000; // 15m
    private static final int LV50_MAX_TICKS = 24000; // 20m
    private static final int MAX_MAX_TICKS = 36000; // 30m

    private static final int PREFERRED_TICKS = 6000; // 5m
    private static final int NEUTRAL_TICKS = 3000; // 2m30s
    private static final int DISLIKED_TICKS = 1500; // 1m15s

    private static final float PREFERRED_SU = 2048f;
    private static final float NEUTRAL_SU = 1024f;
    private static final float DISLIKED_SU = 512f;


    public DynamoPodiumBlockEntity (BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        blockState = new BlockPokemonState();
        bodyAnimation = LerpedFloat.linear();
        bodyAngle = LerpedFloat.angular();
        bodyAngle.startWithValue((AngleHelper.horizontalAngle(state.getOptionalValue(DynamoPodiumBlock.FACING)
                .orElse(Direction.SOUTH)) + 180) % 360);

        headAnimation = LerpedFloat.linear();
        headAngle = LerpedFloat.angular();
        headAngle.startWithValue((AngleHelper.horizontalAngle(state.getOptionalValue(DynamoPodiumBlock.FACING)
                .orElse(Direction.SOUTH)) + 180) % 360);
    }

    public DynamoPodiumBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.DYNAMO_PODIUM.get(), pos, state);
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
        if (pokemon == null && level != null && !level.isClientSide) {
            pokemon = DynamoPodiumHelperServer.getDefaultPokemon(getPlayerByUUID(ownerUUID));
            setChanged();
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
    public int getRemainingTicks() {
        if (level == null || boostEnd == 0) return 0;
        return (int) Math.max(0, boostEnd - level.getGameTime());
    }
    public Set<String> getRenderAspects() { return renderAspects; }
    @Override
    public float getGeneratedSpeed() { return getRemainingTicks() > 0 ? (reversed ? -GENERATED_RPM : GENERATED_RPM) : 0; }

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
            syncPodiumState();
        }
        if (level != null && !level.isClientSide) {
            spawnParticles(getStateFromBlock());
        }
        super.tick();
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
        if (clientPacket) {
            Set<String> synced = new HashSet<>();
            tag.getList("RenderAspects", Tag.TAG_STRING)
                    .forEach(t -> synced.add(t.getAsString()));
            renderAspects = synced;
        }
        boostTicks = tag.getInt("boost_ticks");
        boostEnd = tag.getLong("boost_end");
        stressGenerated = tag.getFloat("stress");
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
        if (clientPacket && pokemon != null) {
            ListTag list = new ListTag();
            pokemon.getAspects().forEach(a -> list.add(StringTag.valueOf(a)));
            tag.put("RenderAspects", list);
        }
        tag.putInt("boost_ticks", boostTicks);
        tag.putLong("boost_end", boostEnd);
        tag.putFloat("stress", stressGenerated);
    }

    public boolean tryFeedBerry(ItemStack stack, boolean simulate) {
        if (getStateFromBlock() == DynamoPodiumBlock.DynamoPodiumState.EMPTY) return false;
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

        boolean likes = DynamoPodiumHelperServer.getPreferredBerryByNature(berry, p);
        boolean dislikes = DynamoPodiumHelperServer.getDislikedBerryByNature(berry, p);

        int ticks;
        float su;
        float pitch;
        if (likes && !dislikes) {
            su = PREFERRED_SU;
            ticks = PREFERRED_TICKS;
            pitch = 1.2f;
        } else if (!likes && dislikes) {
            su = DISLIKED_SU;
            ticks = DISLIKED_TICKS;
            pitch = 0.8f;
        } else {
            su = NEUTRAL_SU;
            ticks = NEUTRAL_TICKS;
            pitch = 1f;
        }

        int remaining = getRemainingTicks();
        if (remaining > 0 && su < stressGenerated) return false;
        if (su > stressGenerated) remaining = 0;
        if (ticks > maxTicks - remaining) return false;
        if (simulate) return true;

        stressGenerated = su;
        boostEnd = level.getGameTime() + remaining + ticks;
        playFeedAndCrySounds(p, pitch);
        if (likes && !dislikes) PodiumHooks.onFeed(p.getOwnerPlayer());

        updateGeneratedRotation();
        syncPodiumState();
        setChanged();
        sendData();

        return true;
    }

    public boolean tryFeedXPCandy(ServerPlayer player, ItemStack stack) {
        if (getStateFromBlock() == DynamoPodiumBlock.DynamoPodiumState.EMPTY) return false;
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

    protected void spawnParticles(DynamoPodiumBlock.DynamoPodiumState state) {
        if (level == null || level.isClientSide) return;
        if (!state.stateIsAtLeast(DynamoPodiumBlock.DynamoPodiumState.CHARGED)) return;

        RandomSource r = level.getRandom();
        if (r.nextInt(32) != 0) return;

        Vec3 pos = Vec3.atBottomCenterOf(worldPosition).add(0, 0.8, 0);
        new SpawnSnowstormParticlePacket(
                ResourceLocation.fromNamespaceAndPath("create_encapsulated", "podium_bolts"), pos
        ).sendToPlayersAround(pos.x, pos.y, pos.z, 64.0, level.dimension(), p -> false);
    }

    private void syncPodiumState() {
        if (level == null || level.isClientSide) return;
        BlockState bs = getBlockState();
        if (DynamoPodiumBlock.getStateOf(bs) == DynamoPodiumBlock.DynamoPodiumState.EMPTY) return;
        DynamoPodiumBlock.DynamoPodiumState wanted = computePodiumState();
        if (DynamoPodiumBlock.getStateOf(bs) != wanted) {
            level.setBlock(worldPosition, bs.setValue(DynamoPodiumBlock.STATE, wanted), 3);
        }
    }

    private DynamoPodiumBlock.DynamoPodiumState computePodiumState() {
        if (getRemainingTicks() <= 0) return DynamoPodiumBlock.DynamoPodiumState.IDLE;
        return stressGenerated >= PREFERRED_SU
                ? DynamoPodiumBlock.DynamoPodiumState.SUPER_CHARGED
                : DynamoPodiumBlock.DynamoPodiumState.CHARGED;
    }

    public DynamoPodiumBlock.DynamoPodiumState getStateFromBlock() {
        return DynamoPodiumBlock.getStateOf(getBlockState());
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
        if (p == null || getStateFromBlock() == DynamoPodiumBlock.DynamoPodiumState.EMPTY) return false;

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
