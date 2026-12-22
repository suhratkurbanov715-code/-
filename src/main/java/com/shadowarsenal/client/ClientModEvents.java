package com.shadowarsenal.client;

import com.shadowarsenal.ShadowArsenalMod;
import com.shadowarsenal.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ShadowArsenalMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.KUSARIGAMA_HOOK.get(), KusarigamaHookRenderer::new);
        event.registerEntityRenderer(ModEntities.THROWN_WAR_FAN.get(), ThrownWarFanRenderer::new);
    }
}
