package com.shadowarsenal.entity;

import com.shadowarsenal.registry.ModEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownWarFanEntity extends ThrowableProjectile {
    private boolean returning = false;
    private int ticks = 0;

    public ThrownWarFanEntity(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public ThrownWarFanEntity(Level level, Player owner, boolean offhand) {
        super(ModEntities.THROWN_WAR_FAN.get(), owner, level);
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        Entity owner = getOwner();
        if (!(owner instanceof Player player) || !player.isAlive()) {
            discard();
            return;
        }

        // Вылет 18 блоков / 14 тиков, затем плавный разворот обратно к игроку
        if (ticks >= 14 || distanceTo(player) >= 18.0D) {
            returning = true;
        }

        if (returning) {
            Vec3 toHand = player.getEyePosition().add(0, -0.25D, 0).subtract(position());
            Vec3 desired = toHand.normalize().scale(2.15D);
            setDeltaMovement(getDeltaMovement().lerp(desired, 0.35D));
            if (toHand.length() < 1.35D || ticks > 70) {
                discard();
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!level().isClientSide && getOwner() instanceof Player player && result.getEntity() instanceof LivingEntity target) {
            // Пробивает врагов на вылете И на обратном пути!
            target.hurt(player.damageSources().playerAttack(player), 7.5F);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        returning = true;
    }
}
