package com.twispan.create_encapsulated.plugins.ponder;

import com.cobblemon.mod.common.CobblemonItems;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.gauge.StressGaugeBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.twispan.create_encapsulated.block.dynamo_podium.DynamoPodiumBlock;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ModScenes {
    public static void slugma_burner(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("slugma_burner", "Slugma Burners");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos burner = util.grid().at(2, 1, 2);
        scene.world().showSection(util.select().position(burner), Direction.DOWN);
        scene.idle(10);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("Slugma Burners are in all ways similar to Blaze Burners in terms of functionality.")
                .pointAt(util.vector().blockSurface(burner, Direction.WEST))
                .placeNearTarget();
        scene.idle(95);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("To get a Slugma Burner, you must first capture a wild Slugma and right click on it with an empty Blaze Burner.")
                .pointAt(util.vector().blockSurface(burner, Direction.WEST))
                .placeNearTarget();
        scene.idle(95);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Alternatively, use the Throw Selected Pokémon hotkey while pointing at a placed empty burner while selecting a valid Slugma from your party.")
                .pointAt(util.vector().blockSurface(burner, Direction.WEST))
                .placeNearTarget();
        scene.idle(105);

        scene.overlay().showText(65)
                .attachKeyFrame()
                .text("To retrieve a Slugma from a burner, simply point at the burner and use the previous hotkey again.")
                .pointAt(util.vector().blockSurface(burner, Direction.WEST))
                .placeNearTarget();
        scene.idle(85);

        scene.overlay().showText(70)
                .attachKeyFrame()
                .text("An Alpha Slugma unfortunately wont fit inside one, same for its evolution, Magcargo.")
                .pointAt(util.vector().blockSurface(burner, Direction.WEST))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(burner), Pointing.DOWN, 15).rightClick()
                .withItem(new ItemStack(Items.OAK_PLANKS));
        scene.idle(7);
        scene.world().modifyBlock(burner, s -> s.setValue(BlazeBurnerBlock.HEAT_LEVEL, BlazeBurnerBlock.HeatLevel.KINDLED), false);
        scene.idle(20);

        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Fueling a Slugma functions similarly to a Blaze Burner.")
                .pointAt(util.vector().blockSurface(burner, Direction.WEST))
                .placeNearTarget();
        scene.idle(80);

        scene.world().modifyBlock(burner, s -> s.setValue(BlazeBurnerBlock.HEAT_LEVEL, BlazeBurnerBlock.HeatLevel.FADING), false);
        scene.idle(20);

        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("However, lower level Slugmas will have shorter burn time duration.")
                .pointAt(util.vector().blockSurface(burner, Direction.WEST))
                .placeNearTarget();
        scene.idle(80);

        scene.overlay().showControls(util.vector().topOf(burner), Pointing.DOWN, 15).rightClick()
                .withItem(new ItemStack(Items.LAVA_BUCKET));
        scene.idle(7);
        scene.world().modifyBlock(burner, s -> s.setValue(BlazeBurnerBlock.HEAT_LEVEL, BlazeBurnerBlock.HeatLevel.KINDLED), false);
        scene.idle(20);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Higher level Slugmas will have their burn time significantly increased, with a Level 100 Slugma, a Lava Bucket makes it burn for more than half an hour.")
                .pointAt(util.vector().blockSurface(burner, Direction.WEST))
                .placeNearTarget();
        scene.idle(100);

        scene.overlay().showControls(util.vector().topOf(burner), Pointing.DOWN, 30).rightClick()
                .withItem(AllItems.BLAZE_CAKE.asStack());
        scene.idle(7);
        scene.world().modifyBlock(burner, s -> s.setValue(BlazeBurnerBlock.HEAT_LEVEL, BlazeBurnerBlock.HeatLevel.SEETHING), false);
        scene.idle(20);

        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Blaze Cakes can also have their duration prolonged.")
                .pointAt(util.vector().blockSurface(burner, Direction.WEST))
                .placeNearTarget();
        scene.idle(80);

        Class<DeployerBlockEntity> teType = DeployerBlockEntity.class;
        scene.world().modifyBlockEntityNBT(util.select().position(4, 1, 2), teType,
                nbt -> nbt.put("HeldItem", AllItems.BLAZE_CAKE.asStack().saveOptional(scene.world().getHolderLookupProvider())));

        scene.world().showSection(util.select().fromTo(3, 0, 5, 2, 0, 5), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 1, 5), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(2, 1, 4, 2, 1, 5), Direction.DOWN);
        scene.idle(10);

        scene.overlay().showText(60)
                .attachKeyFrame()
                .text("Slugma Burners can also be fed automatically with Deployers or Mechanical Arms.")
                .pointAt(util.vector().blockSurface(burner.east(2), Direction.UP));
        scene.idle(80);
    }

    public static void dynamo_podium(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("dynamo_podium", "Generating Rotational Force using Dynamo Podiums");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(10);
        BlockPos podium = util.grid().at(4, 2, 3);
        BlockPos stressometer = util.grid().at(1, 1, 3);

        scene.world().showSection(util.select().fromTo(1, 1, 3, 2, 1, 3), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(3, 1, 3, 4, 1, 3), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(podium), Direction.DOWN);
        scene.idle(10);

        scene.overlay().showText(65)
                .attachKeyFrame()
                .text("Dynamo Podiums are a way to generate SU with electric type Pokémon.")
                .pointAt(util.vector().blockSurface(podium, Direction.WEST))
                .placeNearTarget();
        scene.idle(85);

        scene.overlay().showText(65)
                .attachKeyFrame()
                .text("Currently, only Pikachu and Voltorb are the only ones that can produce SU on these.")
                .pointAt(util.vector().blockSurface(podium, Direction.WEST))
                .placeNearTarget();
        scene.idle(85);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("To place a Pokémon inside the podium, use the throw selected Pokémon hotkey on an empty podium.")
                .pointAt(util.vector().blockSurface(podium, Direction.WEST))
                .placeNearTarget();
        scene.idle(105);

        scene.overlay().showText(100)
                .attachKeyFrame()
                .text("The same hotkey can be used to retrieve the Pokémon, alternatively, breaking the podium returns it to your Party, or PC if your party is full.")
                .pointAt(util.vector().blockSurface(podium, Direction.WEST))
                .placeNearTarget();
        scene.idle(125);

        scene.overlay().showControls(util.vector().topOf(podium), Pointing.DOWN, 15).rightClick()
                .withItem(new ItemStack(CobblemonItems.MAGO_BERRY));
        scene.idle(7);
        scene.world().modifyBlock(podium, s -> s.setValue(DynamoPodiumBlock.STATE, DynamoPodiumBlock.DynamoPodiumState.CHARGED), false);
        scene.idle(5);

        scene.world().setKineticSpeed(util.select().position(podium), 16);
        scene.world().setKineticSpeed(util.select().fromTo(0, 1, 3, 4, 1, 3), 16);
        scene.world().modifyBlockEntityNBT(util.select().position(stressometer), StressGaugeBlockEntity.class, nbt -> {
            nbt.putFloat("Value", 1);
            nbt.putInt("Color", 0x7FFF00);
        });
        scene.effects().rotationSpeedIndicator(util.grid().at(3, 1, 3));
        scene.idle(10);

        scene.overlay().showText(75)
                .attachKeyFrame()
                .text("If you feed the Pokémon a berry it dislikes, it will only generate 512 SU.")
                .pointAt(util.vector().blockSurface(stressometer, Direction.WEST))
                .placeNearTarget();
        scene.idle(95);

        scene.overlay().showControls(util.vector().topOf(podium), Pointing.DOWN, 15).rightClick()
                .withItem(new ItemStack(CobblemonItems.RAZZ_BERRY));
        scene.idle(7);
        scene.world().modifyBlockEntityNBT(util.select().position(stressometer), StressGaugeBlockEntity.class, nbt -> {
            nbt.putFloat("Value", 0.5f);
            nbt.putInt("Color", 0x7FFF00);
        });
        scene.idle(10);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("If you feed it a berry that it neither dislikes or likes, it will generate 1024 SU.")
                .pointAt(util.vector().blockSurface(stressometer, Direction.WEST))
                .placeNearTarget();
        scene.idle(105);

        scene.overlay().showControls(util.vector().topOf(podium), Pointing.DOWN, 15).rightClick()
                .withItem(new ItemStack(CobblemonItems.WIKI_BERRY));
        scene.idle(7);
        scene.world().modifyBlock(podium, s -> s.setValue(DynamoPodiumBlock.STATE, DynamoPodiumBlock.DynamoPodiumState.SUPER_CHARGED), false);
        scene.world().modifyBlockEntityNBT(util.select().position(stressometer), StressGaugeBlockEntity.class, nbt -> {
            nbt.putFloat("Value", 0.25f);
            nbt.putInt("Color", 0x7FFF00);
        });
        scene.idle(10);

        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("If you feed it a berry it likes, it will generate 2048 SU, the highest it can get.")
                .pointAt(util.vector().blockSurface(stressometer, Direction.WEST))
                .placeNearTarget();
        scene.idle(105);

        scene.world().showSection(util.select().fromTo(5, 1, 3, 6, 2, 7), Direction.WEST);
        scene.world().showSection(util.select().fromTo(6, 0, 7, 6, 2, 7), Direction.WEST);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(3, 0, 7, 5, 0, 7), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(3, 1, 4, 3, 1, 7), Direction.DOWN);

        scene.overlay().showText(85)
                .attachKeyFrame()
                .text("The Pokémon on the podium can also be fed with a Deployer or a Mechanical Arm.")
                .pointAt(util.vector().blockSurface(podium, Direction.WEST))
                .placeNearTarget();
        scene.idle(105);
    }
}
