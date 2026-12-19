package com.alteredstates.item;

import com.alteredstates.client.ClientPlayerAccess;
import com.alteredstates.client.animation.FirstPersonRig;
import com.alteredstates.client.render.ConsumeRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

public abstract class AnimatedConsumableItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ConsumeVisuals visuals;

    protected AnimatedConsumableItem(Properties properties, ConsumeVisuals visuals) {
        super(properties);
        this.visuals = visuals;
        GeoItem.registerSyncedAnimatable(this);
    }

    public ConsumeVisuals visuals() { return visuals; }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "first_person_use", state -> {
            ItemDisplayContext perspective = state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE);
            if (!FirstPersonRig.isFirstPerson(perspective)) return PlayState.STOP;

            Player player = ClientPlayerAccess.get();
            boolean using = false;
            if (player != null) {
                InteractionHand hand = FirstPersonRig.handOf(perspective, player);
                using = player.isUsingItem() && player.getUsedItemHand() == hand
                        && player.getUseItem().is(this);
            }

            if (using) {
                if (!state.isCurrentAnimation(visuals.useClip())) state.resetCurrentAnimation();
                return state.setAndContinue(visuals.useClip());
            }
            if (state.isCurrentAnimation(visuals.useClip())) state.resetCurrentAnimation();
            return PlayState.STOP;   // reposo = pose del _fp.geo.json
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) this.renderer = new ConsumeRenderer();
                return this.renderer;
            }
        });
    }
}