package com.alteredstates.mixin;

import com.alteredstates.compat.CuriosCompat;
import com.alteredstates.item.SmokableItem;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Renderiza el fumable equipado en cabeza como un objeto de boca en la vista de primera persona. */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    // Ajuste del cigarrillo en pantalla, en coordenadas locales de cámara.
    private static final float HEAD_VIEW_X = 0.0f;
    private static final float HEAD_VIEW_Y = -0.1f;
    private static final float HEAD_VIEW_Z = 0.06f;

    // Retardo vertical al saltar/caer: factor por velocidad vertical, desplazamiento máximo
    // y rapidez de suavizado (0..1 por frame).
    private static final float JUMP_LAG_FACTOR = 0.12f;
    private static final float JUMP_LAG_MAX = 0.05f;
    private static final float JUMP_LAG_SMOOTHING = 0.25f;

    // Valor suavizado entre frames (estado solo de cliente).
    private static float alteredstates$jumpLag = 0.0f;

    @Inject(
            method = "renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"
                    + "Lnet/minecraft/client/player/LocalPlayer;I)V",
            at = @At("TAIL"))
    private void alteredstates$renderEquippedSmokable(float partialTick, PoseStack poseStack,
                                                      MultiBufferSource.BufferSource buffer, LocalPlayer player,
                                                      int packedLight, CallbackInfo ci) {
        ItemStack head = CuriosCompat.getHeadSmokable(player);
        if (!(head.getItem() instanceof SmokableItem item) || !item.visuals().isCustom()) {
            alteredstates$jumpLag = 0.0f;
            return;
        }

        // Objetivo: 0 en el suelo; en el aire, opuesto a la velocidad vertical.
        float target = 0.0f;
        if (!player.onGround()) {
            target = Mth.clamp((float) -player.getDeltaMovement().y * JUMP_LAG_FACTOR,
                    -JUMP_LAG_MAX, JUMP_LAG_MAX);
        }
        alteredstates$jumpLag = Mth.lerp(JUMP_LAG_SMOOTHING, alteredstates$jumpLag, target);

        // PoseStack propio, ignorando sway, bobbing y lo que otros mods hayan tocado en el de vanilla.
        // Parte de la inversa del modelview actual: modelview * inversa = identidad, o sea,
        // el item queda fijo respecto a la cámara (y sigue la vista del jugador).
        PoseStack headStack = new PoseStack();
        headStack.mulPose(new Matrix4f(RenderSystem.getModelViewMatrix()).invert());
        headStack.translate(HEAD_VIEW_X + item.headOffsetX(),
                HEAD_VIEW_Y + item.headOffsetY() + alteredstates$jumpLag,
                HEAD_VIEW_Z + item.headOffsetZ());
        headStack.scale(0.3f, 0.3f, 0.3f);
        ((ItemInHandRenderer) (Object) this).renderItem(player, head, ItemDisplayContext.HEAD, false,
                headStack, buffer, packedLight);
        buffer.endBatch();   // vacía las pasadas glow/ash antes de salir del render de manos
    }
}