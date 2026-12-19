package com.alteredstates.client.render;

import com.alteredstates.client.animation.ArmAnchor;
import com.alteredstates.client.animation.FirstPersonRig;
import com.alteredstates.item.AnimatedConsumableItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.util.RenderUtil;

public class ConsumeRenderer extends GeoItemRenderer<AnimatedConsumableItem> implements FirstPersonRig.Host {
    private final FirstPersonRig rig = new FirstPersonRig();

    public ConsumeRenderer() { super(new ConsumeModel()); }

    public boolean isFirstPersonRender() {
        return FirstPersonRig.isFirstPerson(this.renderPerspective);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        rig.begin(context);
        super.renderByItem(stack, context, poseStack, bufferSource, packedLight, packedOverlay);
        rig.flush(bufferSource, packedLight);
    }

    @Override
    public void renderRecursively(PoseStack ps, AnimatedConsumableItem item, GeoBone bone, RenderType rt,
                                  MultiBufferSource buf, VertexConsumer vc, boolean isReRender,
                                  float partialTick, int light, int overlay, int colour) {
        if (isFirstPersonRender() && ArmAnchor.isArmBone(bone)) {
            ps.pushPose();
            RenderUtil.prepMatrixForBone(ps, bone);
            if (!isReRender) {
                rig.captureIfArm(ps, bone);
                this.applyRenderLayersForBone(ps, item, bone, rt, buf, vc, partialTick, light, overlay);
            }
            this.renderChildBones(ps, item, bone, rt, buf, vc, isReRender, partialTick, light, overlay, colour);
            ps.popPose();
            return;
        }
        super.renderRecursively(ps, item, bone, rt, buf, vc, isReRender, partialTick, light, overlay, colour);
    }
}