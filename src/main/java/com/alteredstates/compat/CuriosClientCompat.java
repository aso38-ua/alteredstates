package com.alteredstates.compat;

import com.alteredstates.client.render.SmokableCuriosRenderer;
import com.alteredstates.item.SmokableItem;
import com.alteredstates.registry.ModItems;
import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

public class CuriosClientCompat {
    public static void register() {
        for (var holder : ModItems.ITEMS.getEntries()) {
            Item item = holder.get();
            if (item instanceof SmokableItem) {
                CuriosRendererRegistry.register(item, SmokableCuriosRenderer::new);
            }
        }
    }
}