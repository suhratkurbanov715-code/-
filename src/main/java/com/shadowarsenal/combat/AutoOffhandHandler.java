package com.shadowarsenal.combat;

import com.shadowarsenal.ShadowArsenalMod;
import com.shadowarsenal.item.KusarigamaChainItem;
import com.shadowarsenal.item.KusarigamaItem;
import com.shadowarsenal.item.WarFanItem;
import com.shadowarsenal.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ShadowArsenalMod.MOD_ID)
public class AutoOffhandHandler {
    private static final String AUTO_TAG = "ShadowAutoOffhand";

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        Player player = event.player;
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();

        boolean isAutoOff = off.hasTag() && off.getTag().getBoolean(AUTO_TAG);

        // 1) Боевые веера: автоматически переключаем зеркальный веер в левую руку
        if (main.getItem() instanceof WarFanItem) {
            if (off.isEmpty()) {
                ItemStack mirror = new ItemStack(ModItems.WAR_FAN.get());
                mirror.getOrCreateTag().putBoolean(AUTO_TAG, true);
                player.setItemSlot(EquipmentSlot.OFFHAND, mirror);
            }
            return;
        }

        // 2) Одна кусаригама: в правой руке крюк, в левой — цепь + груз фундо
        if (main.getItem() instanceof KusarigamaItem) {
            if (off.isEmpty()) {
                ItemStack chain = new ItemStack(ModItems.KUSARIGAMA_CHAIN.get());
                chain.getOrCreateTag().putBoolean(AUTO_TAG, true);
                player.setItemSlot(EquipmentSlot.OFFHAND, chain);
            }
            return;
        }

        // Очистка автоматической левой руки при смене оружия (исключает дюп предметов)
        if (isAutoOff && (off.getItem() instanceof WarFanItem || off.getItem() instanceof KusarigamaChainItem)) {
            player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        }
    }
}
