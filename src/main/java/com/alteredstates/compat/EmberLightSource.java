package com.alteredstates.compat;

import com.alteredstates.item.ISmokableItem;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSource;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EmberLightSource extends ItemLightSource {
    private static final int MAX_LIGHT = 10; // brasa suave; una antorcha es 14

    public EmberLightSource(ResourceLocation id, Item item) {
        super(id, item, true); // true = no emite bajo el agua
    }

    @Override
    public int getLuminance(ItemStack stack) {
        if (!(stack.getItem() instanceof ISmokableItem smokable)) return 0;
        Level level = Minecraft.getInstance().level;
        if (level == null) return 0;
        float glow = smokable.emberState(stack).level((float) level.getGameTime());
        return Math.round(Math.min(1f, glow) * MAX_LIGHT);
    }
}