package com.twispan.create_encapsulated.registries;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameRules;

public class ModGameRules {
    public static GameRules.Key<GameRules.IntegerValue> HONEY_RADIUS;

    public static void register() {
        HONEY_RADIUS = GameRules.register("saccharineLeavesHoneyRadius",
                GameRules.Category.MISC,
                GameRules.IntegerValue.create(5, (server, value) -> {
                    int requested = value.get();
                    int allowed = Math.clamp(requested, 1, 16);
                    if (requested == allowed) return;

                    value.set(allowed, server);
                    Component message = Component.translatable(
                            "message.create_encapsulated.honey_radius_limit", requested, allowed)
                            .withStyle(ChatFormatting.RED);
                    server.getPlayerList().getPlayers().stream()
                            .filter(player -> player.hasPermissions(2))
                            .forEach(player -> player.sendSystemMessage(message));
                }));
    }
}
