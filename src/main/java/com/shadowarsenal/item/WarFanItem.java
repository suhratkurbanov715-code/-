package com.shadowarsenal.item;

import com.shadowarsenal.combat.ComboSystem;
import com.shadowarsenal.entity.ThrownWarFanEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class WarFanItem extends SwordItem {
    public WarFanItem(Tier tier, int dmg, float speed, Properties props) {
        super(tier, dmg, speed, props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player) {
            int stage = ComboSystem.advance(player, "war_fans", 3);
            if (stage == 3) {
                target.hurt(player.damageSources().playerAttack(player), 6.5F);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ThrownWarFanEntity fan = new ThrownWarFanEntity(level, player, hand == InteractionHand.OFF_HAND);
            Vec3 look = player.getLookAngle().normalize();
            fan.setPos(player.getX() + look.x * 0.7D, player.getEyeY() - 0.15D, player.getZ() + look.z * 0.7D);
            fan.setDeltaMovement(look.scale(1.85D));
            level.addFreshEntity(fan);

            player.getCooldowns().addCooldown(this, 10);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.85F, 1.45F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
