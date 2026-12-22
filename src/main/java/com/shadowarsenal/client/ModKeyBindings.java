package com.shadowarsenal.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.shadowarsenal.ShadowArsenalMod;
import com.shadowarsenal.item.CompositeSwordItem;
import com.shadowarsenal.item.KatanaItem;
import com.shadowarsenal.item.KusarigamaItem;
import com.shadowarsenal.item.WarFanItem;
import com.shadowarsenal.network.InspectPacket;
import com.shadowarsenal.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ShadowArsenalMod.MOD_ID, value = Dist.CLIENT)
public class ModKeyBindings {
    public static final KeyMapping INSPECT_KEY = new KeyMapping(
            "key.shadowarsenal.inspect",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.shadowarsenal"
    );

    @Mod.EventBusSubscriber(modid = ShadowArsenalMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class Registration {
        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            event.register(INSPECT_KEY);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        while (INSPECT_KEY.consumeClick()) {
            Item held = mc.player.getMainHandItem().getItem();
            String id = null;
            if (held instanceof KusarigamaItem) id = "kusarigama";
            else if (held instanceof CompositeSwordItem) id = "composite_sword";
            else if (held instanceof WarFanItem) id = "war_fans";
            else if (held instanceof KatanaItem) id = "katana";

            if (id != null) {
                InspectAnimationHandler.startRemote(mc.player.getId(), id, 56);
                ModNetwork.CHANNEL.sendToServer(new InspectPacket(mc.player.getId(), id, 56));
            }
        }
    }
}
