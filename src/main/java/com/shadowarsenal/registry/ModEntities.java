package com.shadowarsenal.registry;

import com.shadowarsenal.ShadowArsenalMod;
import com.shadowarsenal.entity.KusarigamaHookEntity;
import com.shadowarsenal.entity.ThrownWarFanEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ShadowArsenalMod.MOD_ID);

    public static final RegistryObject<EntityType<KusarigamaHookEntity>> KUSARIGAMA_HOOK =
            ENTITIES.register("kusarigama_hook",
                    () -> EntityType.Builder.<KusarigamaHookEntity>of(KusarigamaHookEntity::new, MobCategory.MISC)
                            .sized(0.45F, 0.45F)
                            .clientTrackingRange(64)
                            .updateInterval(1)
                            .build("kusarigama_hook"));

    public static final RegistryObject<EntityType<ThrownWarFanEntity>> THROWN_WAR_FAN =
            ENTITIES.register("thrown_war_fan",
                    () -> EntityType.Builder.<ThrownWarFanEntity>of(ThrownWarFanEntity::new, MobCategory.MISC)
                            .sized(0.65F, 0.35F)
                            .clientTrackingRange(48)
                            .updateInterval(1)
                            .build("thrown_war_fan"));
}
