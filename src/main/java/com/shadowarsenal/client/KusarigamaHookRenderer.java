package com.shadowarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.shadowarsenal.entity.KusarigamaHookEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class KusarigamaHookRenderer extends EntityRenderer<KusarigamaHookEntity> {
    private static final ResourceLocation TEX = new ResourceLocation("shadowarsenal", "textures/entity/chain_iron.png");

    public KusarigamaHookRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(KusarigamaHookEntity entity, float yaw, float partialTick,
                       PoseStack ps, MultiBufferSource buffer, int light) {
        super.render(entity, yaw, partialTick, ps, buffer, light);
        if (!(entity.getOwner() instanceof Player owner)) return;

        // Отрисовка живой цепи от руки владельца к летящему крюку (4 вершины = корректный QUAD для Forge 1.20.1)
        Vec3 handOffset = new Vec3(entity.isOffhandHook() ? -0.35D : 0.35D, -0.32D, 0.25D)
                .yRot(-Mth.lerp(partialTick, owner.yRotO, owner.getYRot()) * Mth.DEG_TO_RAD);
        Vec3 start = owner.getPosition(partialTick).add(0, owner.getEyeHeight(), 0).add(handOffset);
        Vec3 end = entity.getPosition(partialTick);
        Vec3 diff = start.subtract(end);
        Vec3 perp = diff.cross(new Vec3(0, 1, 0));
        if (perp.lengthSqr() < 1.0E-4D) {
            perp = new Vec3(1, 0, 0);
        }
        perp = perp.normalize().scale(0.032D);

        ps.pushPose();
        VertexConsumer vc = buffer.getBuffer(RenderType.entitySolid(TEX));
        Matrix4f mat = ps.last().pose();
        int segments = 16;
        for (int i = 0; i < segments; i++) {
            float u0 = i / (float) segments;
            float u1 = (i + 1) / (float) segments;
            float sag0 = Mth.sin(u0 * Mth.PI) * 0.22F;
            float sag1 = Mth.sin(u1 * Mth.PI) * 0.22F;

            float x0 = (float) (diff.x * u0);
            float y0 = (float) (diff.y * u0 - sag0);
            float z0 = (float) (diff.z * u0);
            float x1 = (float) (diff.x * u1);
            float y1 = (float) (diff.y * u1 - sag1);
            float z1 = (float) (diff.z * u1);
            float px = (float) perp.x;
            float py = (float) perp.y;
            float pz = (float) perp.z;

            vc.vertex(mat, x0 - px, y0 - py, z0 - pz)
                    .color(148, 160, 178, 255).uv(0F, u0 * 8F).overlayCoords(0).uv2(light).normal(0, 1, 0).endVertex();
            vc.vertex(mat, x0 + px, y0 + py, z0 + pz)
                    .color(148, 160, 178, 255).uv(1F, u0 * 8F).overlayCoords(0).uv2(light).normal(0, 1, 0).endVertex();
            vc.vertex(mat, x1 + px, y1 + py, z1 + pz)
                    .color(148, 160, 178, 255).uv(1F, u1 * 8F).overlayCoords(0).uv2(light).normal(0, 1, 0).endVertex();
            vc.vertex(mat, x1 - px, y1 - py, z1 - pz)
                    .color(148, 160, 178, 255).uv(0F, u1 * 8F).overlayCoords(0).uv2(light).normal(0, 1, 0).endVertex();
        }
        ps.popPose();

        // Вращение самого крюка (используется 3D модель из assets/shadowarsenal/models/obj/kusarigama.obj)
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(yaw));
        ps.mulPose(Axis.ZP.rotationDegrees((entity.tickCount + partialTick) * 32F));
        ps.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(KusarigamaHookEntity entity) {
        return TEX;
    }
}
