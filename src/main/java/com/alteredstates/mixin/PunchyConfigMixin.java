package com.alteredstates.mixin;

import com.alteredstates.client.animation.FirstPersonRig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;

@Pseudo
@Mixin(targets = "punchy.config.PunchyConfig")
public class PunchyConfigMixin {

    @Inject(method = "isModEnabled()Z", at = @At("HEAD"), cancellable = true, require = 0)
    private static void alteredstates$disablePunchyForRigItems(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        if (alteredstates$usesRig(mc.player.getItemInHand(InteractionHand.MAIN_HAND))
                || alteredstates$usesRig(mc.player.getItemInHand(InteractionHand.OFF_HAND))) {
            cir.setReturnValue(false);
        }
    }

    /** Mismo criterio que ItemRendererMixin: el renderer del ítem es un FirstPersonRig.Host y lo pide. */
    private static boolean alteredstates$usesRig(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof GeoItem)) return false;
        return GeoRenderProvider.of(stack).getGeoItemRenderer() instanceof FirstPersonRig.Host host
                && host.usesFirstPersonRig(stack);
    }
}