package com.alteredstates.mixin;

import com.alteredstates.client.animation.FirstPersonRig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import com.alteredstates.item.SmokableItem;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.Villager;

/**
 * Sustituye el render vanilla del ítem en primera persona (mano derecha E izquierda) por el del propio
 * renderer del ítem, aplicando antes el origen canónico del rig (espejado si es la mano izquierda).
 * El contexto FIRST_PERSON_LEFT/RIGHT_HAND ya indica el lado físico: no se mira getMainArm().
 *
 * Qué se salta al cancelar: ItemRenderer#render, o sea la transformación "display" del JSON del
 * modelo y el recentrado -0.5. Así los display de firstperson_* dejan de afectar a la animación.
 * Lo que NO se salta: bobbing, equip y swing de ItemInHandRenderer, que ya están en el PoseStack.
 */
@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    @Unique private static int alteredstates$dbg;

    @Inject(
        method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;"
               + "Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;"
               + "Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
        at = @At("HEAD"),
        cancellable = true)
    private void alteredstates$firstPersonRig(LivingEntity entity, ItemStack stack, ItemDisplayContext ctx,
                                              boolean leftHand, PoseStack poseStack, MultiBufferSource buffer,
                                              Level level, int light, int overlay, int seed, CallbackInfo ci) {
        // Primera persona, cualquiera de las dos manos. Todo lo demás sigue por el camino vanilla.
        if (!FirstPersonRig.isFirstPerson(ctx)) return;

        BlockEntityWithoutLevelRenderer renderer = GeoRenderProvider.of(stack).getGeoItemRenderer();
        if (!(renderer instanceof FirstPersonRig.Host host) || !host.usesFirstPersonRig(stack)) {
            return;
        }

        // OJO: a diferencia de Immersive Eating NO salimos si el jugador está "usando" el ítem:
        // fumar ES usar el ítem y queremos que pase por el rig también entonces.
        //poseStack.pushPose();
        //FirstPersonRig.applyOrigin(poseStack, ctx);

        poseStack.pushPose();
        //var in = new org.joml.Matrix4f(poseStack.last().pose());
        FirstPersonRig.applyOrigin(poseStack, ctx);
        /*if ((alteredstates$dbg++ % 30) == 0) {
            var out = poseStack.last().pose();
            com.alteredstates.AlteredStates.LOGGER.info(
                    "[mixin-dbg] ctx={} detIn={} posIn=({},{},{}) detOut={} posOut=({},{},{})",
                    ctx, in.determinant(), in.m30(), in.m31(), in.m32(),
                    out.determinant(), out.m30(), out.m31(), out.m32());
        }*/

        renderer.renderByItem(stack, ctx, poseStack, buffer, light, overlay);
        poseStack.popPose();
        ci.cancel();
    }

    // Ajuste en el espacio de CustomHeadLayer (1 px de modelo de entidad = 0.1).
    // DY = -0.1875 cancela exactamente la subida que vanilla aplica a aldeanos.
    @Unique private static final float alteredstates$NOSE_DX = 0.15f;
    @Unique private static final float alteredstates$NOSE_DY = -0.1875f;
    @Unique private static final float alteredstates$NOSE_DZ = 0.0f;

    @Inject(
            method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;"
                    + "Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At("HEAD"))
    private void alteredstates$noseHeadOffset(LivingEntity entity, ItemStack stack, ItemDisplayContext ctx,
                                              boolean leftHand, PoseStack poseStack, MultiBufferSource buffer,
                                              Level level, int light, int overlay, int seed, CallbackInfo ci) {
        if (ctx != ItemDisplayContext.HEAD || !(stack.getItem() instanceof SmokableItem)) return;
        if (!(entity instanceof Villager || entity instanceof ZombieVillager)) return;
        poseStack.translate(alteredstates$NOSE_DX, alteredstates$NOSE_DY, alteredstates$NOSE_DZ);
    }
}
