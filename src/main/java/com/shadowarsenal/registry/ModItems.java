package com.shadowarsenal.registry;

import com.shadowarsenal.ShadowArsenalMod;
import com.shadowarsenal.item.CompositeSwordItem;
import com.shadowarsenal.item.KatanaItem;
import com.shadowarsenal.item.KusarigamaChainItem;
import com.shadowarsenal.item.KusarigamaItem;
import com.shadowarsenal.item.WarFanItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ShadowArsenalMod.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ShadowArsenalMod.MOD_ID);

    public static final RegistryObject<Item> KUSARIGAMA = ITEMS.register("kusarigama",
            () -> new KusarigamaItem(Tiers.NETHERITE, 4, -2.2F, new Item.Properties().stacksTo(1)));

    // Вспомогательная модель цепи + груза фундо для левой руки при удержании 1 кусаригамы
    public static final RegistryObject<Item> KUSARIGAMA_CHAIN = ITEMS.register("kusarigama_chain",
            () -> new KusarigamaChainItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> COMPOSITE_SWORD = ITEMS.register("composite_sword",
            () -> new CompositeSwordItem(Tiers.NETHERITE, 7, -2.6F, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> WAR_FAN = ITEMS.register("war_fan",
            () -> new WarFanItem(Tiers.NETHERITE, 2, -1.7F, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> KATANA = ITEMS.register("katana",
            () -> new KatanaItem(Tiers.NETHERITE, 6, -2.1F, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<CreativeModeTab> ARSENAL_TAB = TABS.register("arsenal_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.shadowarsenal"))
                    .icon(() -> new ItemStack(KUSARIGAMA.get()))
                    .displayItems((params, output) -> {
                        output.accept(KUSARIGAMA.get());
                        output.accept(COMPOSITE_SWORD.get());
                        output.accept(WAR_FAN.get());
                        output.accept(KATANA.get());
                    }).build());
}
