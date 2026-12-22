package com.shadowarsenal.item;

import com.shadowarsenal.combat.ComboSystem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class CompositeSwordItem extends SwordItem {
    public CompositeSwordItem(Tier tier, int dmg, float speed, Properties props) {
        super(tier, dmg, speed, props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player) {
            int stage = ComboSystem.advance(player, "composite_sword", 4);
            // Сегментированный хлыст на 3 и 4 ударе бьёт по расширенному сектору
            if (stage >= 3) {
                whipSweep(player, stage == 4 ? 14.0F : 10.5F, stage == 4 ? 5.5D : 4.2D);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            whipSweep(player, 11.5F, 5.5D);
            player.getCooldowns().addCooldown(this, 18);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void whipSweep(Player player, float damage, double range) {
        Vec3 forward = player.getLookAngle().normalize();
        Vec3 center = player.getEyePosition().add(forward.scale(range * 0.55D));
        AABB box = new AABB(center, center).inflate(range * 0.65D, 1.5D, range * 0.65D);

        List<LivingEntity> targets = player.level().getEntitiesOfClass(
                LivingEntity.class, box, e -> e != player && e.isAlive());
        for (LivingEntity e : targets) {
            e.hurt(player.damageSources().playerAttack(player), damage);
            e.knockback(0.45D, -forward.x, -forward.z);
        }
    }
}
