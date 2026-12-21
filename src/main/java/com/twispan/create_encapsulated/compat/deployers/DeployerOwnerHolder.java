package com.twispan.create_encapsulated.compat.deployers;

import net.minecraft.world.entity.player.Player;

public class DeployerOwnerHolder {
    public static final ThreadLocal<Player> STAND_IN = new ThreadLocal<>();
}
