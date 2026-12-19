package com.alteredstates.client.render;

import com.alteredstates.item.AnimatedConsumableItem;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;

public class ConsumeModel extends GeoModel<AnimatedConsumableItem> {
    @Override
    public ResourceLocation getModelResource(AnimatedConsumableItem a) { return a.visuals().model(); }

    @Override
    public ResourceLocation getModelResource(AnimatedConsumableItem a, @Nullable GeoRenderer<AnimatedConsumableItem> r) {
        if (r instanceof ConsumeRenderer cr && cr.isFirstPersonRender()) return a.visuals().fpModel();
        return a.visuals().model();
    }

    @Override
    public ResourceLocation getTextureResource(AnimatedConsumableItem a) { return a.visuals().texture(); }

    @Override
    public ResourceLocation getAnimationResource(AnimatedConsumableItem a) { return a.visuals().fpAnimation(); }
}