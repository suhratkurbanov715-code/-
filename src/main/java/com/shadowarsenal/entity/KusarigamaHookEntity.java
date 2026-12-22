package com.shadowarsenal.entity;

import com.shadowarsenal.registry.ModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class KusarigamaHookEntity extends ThrowableProjectile {
    private static final EntityDataAccessor<Boolean> DATA_OFFHAND =
            SynchedEntityData.defineId(KusarigamaHookEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DUAL =
            SynchedEntityData.defineId(KusarigamaHookEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_RETURNING =
            SynchedEntityData.defineId(KusarigamaHookEntity.class, EntityDataSerializers.BOOLEAN);

    private int lifeTicks = 0;

    public KusarigamaHookEntity(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    public KusarigamaHookEntity(Level level, Player owner, boolean offhand, boolean dual) {
        super(ModEntities.KUSARIGAMA_HOOK.get(), owner, level);
        this.entityData.set(DATA_OFFHAND, offhand);
        this.entityData.set(DATA_DUAL, dual);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_OFFHAND, false);
        this.entityData.define(DATA_DUAL, false);
        this.entityData.define(DATA_RETURNING, false);
    }

    public boolean isOffhandHook() {
        return this.entityData.get(DATA_OFFHAND);
    }

    @Override
    protected float getGravity() {
        return 0.012F;
    }

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;
        Entity owner = getOwner();
        if (!(owner instanceof Player player) || !player.isAlive()) {
            discard();
            return;
        }

        double maxDist = player.isFallFlying() ? 42.0D : 32.0D;
        if (distanceTo(player) > maxDist || lifeTicks > 48) {
            this.entityData.set(DATA_RETURNING, true);
        }

        if (this.entityData.get(DATA_RETURNING)) {
            Vec3 toPlayer = player.getEyePosition().subtract(position());
            double returnSpeed = player.isFallFlying()
                    ? Math.max(4.8D, player.getDeltaMovement().length() * 2.4D + 2.5D)
                    : 3.1D;
            setDeltaMovement(toPlayer.normalize().scale(returnSpeed));
            if (toPlayer.length() < 1.8D) {
                discard();
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!level().isClientSide && getOwner() instanceof Player player && result.getEntity() instanceof LivingEntity target) {
            boolean dual = this.entityData.get(DATA_DUAL);
            float dmg = dual ? 10.0F : 5.5F;
            target.hurt(player.damageSources().playerAttack(player), dmg);

            // Притягиваем цель к игроку (вдвое быстрее при двойном хвате)
            double pullStrength = dual ? 2.15D : 1.15D;
            Vec3 pull = player.position().subtract(target.position()).normalize().scale(pullStrength);
            target.setDeltaMovement(pull.x, Math.max(0.32D, pull.y + 0.25D), pull.z);
            target.hurtMarked = true;
            this.entityData.set(DATA_RETURNING, true);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!level().isClientSide && getOwner() instanceof Player player) {
            boolean dual = this.entityData.get(DATA_DUAL);
            Vec3 hitPos = result.getLocation();
            Vec3 dir = hitPos.subtract(player.position()).normalize();

            // Мощный рывок крюка-кошки, идеально сочетающийся с элитрами
            double boost = player.isFallFlying() ? (dual ? 2.55D : 1.95D) : (dual ? 1.85D : 1.35D);
            Vec3 nextVel = player.isFallFlying()
                    ? player.getDeltaMovement().scale(0.55D).add(dir.scale(boost))
                    : dir.scale(boost).add(0, 0.36D, 0);

            player.setDeltaMovement(nextVel);
            player.hurtMarked = true;
            player.fallDistance = 0.0F;
            this.entityData.set(DATA_RETURNING, true);
        }
    }
}
