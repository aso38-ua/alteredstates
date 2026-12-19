package com.alteredstates.compat;

import com.alteredstates.AlteredStates;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = AlteredStates.MOD_ID)
public class CuriosEvents {
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!CompatManager.CURIOS) return;
        if (event.getEntity() instanceof ServerPlayer player) {
            CuriosCompat.tickWorn(player);
        }
    }
}