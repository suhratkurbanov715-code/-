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

public class KatanaItem extends SwordItem {
    public KatanaItem(Tier tier, int dmg, float speed, Properties props) {
        super(tier, dmg, speed, props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player) {
            int stage = ComboSystem.advance(player, "katana", 3);
            if (stage == 3) {
                target.hurt(player.damageSources().playerAttack(player), 6.0F);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            Vec3 dash = player.getLookAngle().multiply(1, 0.2D, 1).normalize().scale(1.65D);
            player.setDeltaMovement(dash.x, 0.2D, dash.z);
            player.hurtMarked = true;

            AABB slash = player.getBoundingBox().inflate(2.8D, 1.0D, 2.8D).move(dash.scale(1.8D));
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, slash, ent -> ent != player)) {
                e.hurt(player.damageSources().playerAttack(player), 12.5F);
            }
            player.getCooldowns().addCooldown(this, 24);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
