package com.shadowarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Исправляет баг, при котором кусаригама в левой руке смотрела лезвием на игрока.
 * При рендере HumanoidArm.LEFT зеркалируем поворот вокруг оси X (180°) и слегка отводим вниз.
 */
public class KusarigamaClientSetup {
    public static void applyCorrectedArmTransform(PoseStack poseStack, HumanoidArm arm, boolean isChainOnly) {
        if (arm == HumanoidArm.LEFT) {
            // КЛЮЧЕВОЕ ИСПРАВЛЕНИЕ: направляем вниз и вперёд вместо разворота к камере игрока
            if (isChainOnly) {
                poseStack.translate(0.02D, -0.14D, -0.04D);
                poseStack.mulPose(Axis.XP.rotationDegrees(0.0F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(8.0F));
            } else {
                poseStack.translate(-0.04D, -0.12D, -0.08D);
                poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(-12.0F));
            }
        } else {
            poseStack.translate(0.04D, 0.02D, -0.05D);
            poseStack.mulPose(Axis.XP.rotationDegrees(-18.0F));
        }
    }
}
