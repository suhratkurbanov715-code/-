package com.shadowarsenal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shadowarsenal.ShadowArsenalMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = ShadowArsenalMod.MOD_ID, value = Dist.CLIENT)
public class InspectAnimationHandler {
    private record ActiveInspect(String weaponId, long startGameTime, int durationTicks) {}
    private static final Map<Integer, ActiveInspect> ACTIVE = new HashMap<>();

    public static void startRemote(int entityId, String weaponId, int durationTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        ACTIVE.put(entityId, new ActiveInspect(weaponId, mc.level.getGameTime(), durationTicks));
    }

    private static float getProgress(int entityId, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        ActiveInspect state = ACTIVE.get(entityId);
        if (state == null || mc.level == null) return -1F;
        float elapsed = (mc.level.getGameTime() - state.startGameTime) + partialTick;
        if (elapsed >= state.durationTicks) {
            ACTIVE.remove(entityId);
            return -1F;
        }
        return Mth.clamp(elapsed / state.durationTicks, 0F, 1F);
    }

    // 1-е лицо
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float p = getProgress(mc.player.getId(), event.getPartialTick());
        if (p < 0F) return;

        ActiveInspect st = ACTIVE.get(mc.player.getId());
        if (st == null) return;

        PoseStack ps = event.getPoseStack();
        float env = Mth.sin(p * Mth.PI);
        switch (st.weaponId) {
            case "kusarigama" -> {
                ps.translate(0.0F, env * 0.08F, -env * 0.12F);
                ps.mulPose(Axis.XP.rotationDegrees(Mth.sin(p * Mth.PI * 4) * 140F));
            }
            case "composite_sword" -> {
                ps.translate(0.0F, env * 0.12F, -0.15F * env);
                ps.mulPose(Axis.YP.rotationDegrees(p * 360F));
            }
            case "war_fans" -> {
                ps.mulPose(Axis.ZP.rotationDegrees(p * 720F));
                ps.translate(0.0F, env * 0.06F, 0.0F);
            }
            case "katana" -> {
                ps.mulPose(Axis.YP.rotationDegrees(Mth.sin(p * Mth.PI * 2) * 85F));
                ps.mulPose(Axis.ZP.rotationDegrees(p > 0.78F ? 65F * ((p - 0.78F) / 0.22F) : 12F * env));
            }
        }
    }

    // 3-е лицо — видно другим игрокам и при нажатии F5!
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        AbstractClientPlayer player = (AbstractClientPlayer) event.getEntity();
        float p = getProgress(player.getId(), event.getPartialTick());
        if (p < 0F) return;

        PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
        float env = Mth.sin(p * Mth.PI);
        model.rightArm.xRot = -1.1F - env * 0.5F;
        model.rightArm.yRot = -0.35F * env;
        model.leftArm.xRot = -0.65F - env * 0.35F;
        model.leftArm.yRot = 0.28F * env;
    }
}
