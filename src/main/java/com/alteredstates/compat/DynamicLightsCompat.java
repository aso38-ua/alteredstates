package com.alteredstates.compat;

import com.alteredstates.item.ISmokableItem;
import com.mojang.logging.LogUtils;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSources;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;

public final class DynamicLightsCompat {
    private static final Logger LOGGER = LogUtils.getLogger();

    private DynamicLightsCompat() {}

    public static void init() {
        int count = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            if (!(item instanceof ISmokableItem)) continue;
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            if (!key.getNamespace().equals("alteredstates")) continue;
            ItemLightSources.registerItemLightSource(new EmberLightSource(
                    ResourceLocation.fromNamespaceAndPath("alteredstates", "ember/" + key.getPath()),
                    item));
            count++;
        }
        // SDL solo copia las fuentes registradas por código a su mapa de consulta dentro de load():
        // lo forzamos ahora para no depender de si su recarga ya ocurrió antes de nuestro registro.
        ItemLightSources.load(Minecraft.getInstance().getResourceManager());
        LOGGER.info("[AlteredStates] Dynamic lights: {} fuentes de luz registradas", count);
    }
}