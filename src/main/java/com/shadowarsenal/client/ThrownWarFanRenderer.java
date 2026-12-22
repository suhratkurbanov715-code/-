package com.shadowarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shadowarsenal.entity.ThrownWarFanEntity;
import com.shadowarsenal.registry.ModItems;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ThrownWarFanRenderer extends EntityRenderer<ThrownWarFanEntity> {
    private final ItemRenderer itemRenderer;
    private final ItemStack fanStack = new ItemStack(ModItems.WAR_FAN.get());

    public ThrownWarFanRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.itemRenderer = ctx.getItemRenderer();
    }

    @Override
    public void render(ThrownWarFanEntity entity, float yaw, float partialTick,
                       PoseStack ps, MultiBufferSource buffer, int light) {
        ps.pushPose();
        ps.mulPose(Axis.XP.rotationDegrees(90F));
        ps.mulPose(Axis.ZP.rotationDegrees((entity.tickCount + partialTick) * 48F));
        ps.scale(1.15F, 1.15F, 1.15F);
        this.itemRenderer.renderStatic(
                fanStack,
                ItemDisplayContext.FIXED,
                light,
                OverlayTexture.NO_OVERLAY,
                ps,
                buffer,
                entity.level(),
                entity.getId()
        );
        ps.popPose();
        super.render(entity, yaw, partialTick, ps, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownWarFanEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
