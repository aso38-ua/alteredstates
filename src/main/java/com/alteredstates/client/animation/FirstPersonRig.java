package com.alteredstates.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.GeoBone;
import net.minecraft.world.item.ItemStack;

/**
 * Fija DÓNDE aparece en pantalla el origen del modelo de Blockbench en primera persona, y recoge los
 * brazos (ArmAnchor) que hay que dibujar después del ítem.
 *
 * Convención de autoría (la misma de Immersive Eating): los huesos se llaman rightArm / leftArm /
 * camera, el brazo derecho está en X negativo y el modelo se anima tal cual en Blockbench. Si el
 * origen está bien calibrado, lo que ves en Blockbench es lo que ves en el juego, sin rotaciones
 * sueltas en ningún renderer.
 *
 * Una instancia por renderer (guarda los brazos del frame actual). Lo estático es la calibración.
 *
 * MANO IZQUIERDA (paso 1b, hecho): el contexto FIRST_PERSON_LEFT_HAND que pasa vanilla corresponde al
 * lado físico de la mano (offhand de un diestro O mano principal de un zurdo), así que no hace falta
 * mirar getMainArm(). Se reutiliza el MISMO geo _fp espejándolo respecto al ancla de la mano
 * (scale(-1,1,1) antes del origen) y se dibuja el brazo contrario (rightArm -> brazo izquierdo).
 * El item no necesita geo/animación aparte para la izquierda.
 */
public final class FirstPersonRig {

    /**
     * CALIBRACIÓN: desplazamiento respecto al ancla de mano de vanilla.
     * Valores de partida = los que usa Immersive Eating (tomados de su mod, ver notas). Son mutables
     * a propósito para poder ajustarlos en caliente con un comando de desarrollo, sin reiniciar.
     */
    public static volatile float originX = -0.5f;
    public static volatile float originY = -0.51f;
    public static volatile float originZ = -0.5f;

    /** Los renderers que quieran el rig se anuncian con esta interfaz; el mixin solo actúa sobre ellos. */
    public interface Host {
        /** El mixin solo desvía el render de este ítem si devuelve true. */
        default boolean usesFirstPersonRig(ItemStack stack) {
            return true;
        }
    }

    private final List<ArmAnchor.Captured> captured = new ArrayList<>();

    /** true mientras se dibuja el frame actual en la mano izquierda (modelo espejado). */
    private boolean mirrored;

    // ---------------------------------------------------------------- contexto

    /** Primera persona, cualquiera de las dos manos. */
    public static boolean isFirstPerson(ItemDisplayContext ctx) {
        return ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
    }

    /** Lado físico (pantalla) en el que se dibuja este contexto. */
    public static boolean isLeft(ItemDisplayContext ctx) {
        return ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
    }

    /**
     * InteractionHand que corresponde a un contexto de primera persona: el lado de pantalla del
     * contexto es el brazo principal -> MAIN_HAND, si no -> OFF_HAND.
     */
    public static InteractionHand handOf(ItemDisplayContext ctx, Player player) {
        HumanoidArm side = isLeft(ctx) ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
        return side == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    /**
     * Lo llama el mixin justo antes de renderByItem. Para la mano izquierda se espeja TODA la escena
     * respecto al ancla de la mano de vanilla antes de aplicar el origen: la posición del modelo
     * queda reflejada (equivale a x' = -1 - originX de Immersive Eating) y la geometría espejada.
     */
    public static void applyOrigin(PoseStack poseStack, ItemDisplayContext ctx) {
        if (isLeft(ctx)) {
            poseStack.scale(-1.0f, 1.0f, 1.0f);
        }
        poseStack.translate(originX, originY, originZ);
    }

    // ---------------------------------------------------------------- ciclo de un frame

    /** Al empezar renderByItem. */
    public void begin(ItemDisplayContext ctx) {
        captured.clear();
        mirrored = isLeft(ctx);
    }

    /**
     * En renderRecursively, tras RenderUtil.prepMatrixForBone: si el hueso es un brazo, lo captura y
     * devuelve true (el caller NO debe dibujar los cubos de ese hueso, pero sí sus hijos).
     */
    public boolean captureIfArm(PoseStack poseStack, GeoBone bone) {
        if (!ArmAnchor.isArmBone(bone)) return false;
        ArmAnchor.Captured c = ArmAnchor.capture(poseStack, bone, mirrored, new Matrix4f());
        if (c != null) captured.add(c);
        return true;
    }

    /** Al terminar renderByItem (las matrices capturadas son absolutas: el orden respecto al ítem da igual). */
    public void flush(MultiBufferSource buffer, int packedLight) {
        for (ArmAnchor.Captured c : captured) ArmAnchor.render(c, buffer, packedLight, mirrored);
        captured.clear();
    }
}
