package com.alteredstates.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Solo se carga en cliente: aísla Minecraft/LocalPlayer de las clases comunes (items). */
public final class ClientPlayerAccess {
    private ClientPlayerAccess() {}

    public static Player get() {
        return Minecraft.getInstance().player;
    }
}