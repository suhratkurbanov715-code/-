package com.shadowarsenal.item;

import com.shadowarsenal.combat.ComboSystem;
import com.shadowarsenal.entity.KusarigamaHookEntity;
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

public class KusarigamaItem extends SwordItem {
    public static final String TAG_HOOK_OUT = "HookDeployed";

    public KusarigamaItem(Tier tier, int dmg, float speed, Properties props) {
        super(tier, dmg, speed, props);
    }

    public static boolean isDualWielding(Player player) {
        return player.getMainHandItem().getItem() instanceof KusarigamaItem
                && player.getOffhandItem().getItem() instanceof KusarigamaItem;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player) {
            int stage = ComboSystem.advance(player, "kusarigama", 3);
            boolean dual = isDualWielding(player);
            float baseMult = stage == 3 ? 1.55F : (stage == 2 ? 1.25F : 1.0F);
            float dualMult = dual ? 2.0F : 1.0F; // Двойной хват = 2x урон!

            if (stage == 3) {
                Vec3 pull = player.position().subtract(target.position()).normalize().scale(dual ? 1.35D : 0.72D);
                target.push(pull.x, 0.34D, pull.z);
            }
            target.hurt(player.damageSources().playerAttack(player), 4.5F * baseMult * dualMult);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            boolean dual = isDualWielding(player);

            // Выпускаем ТОЛЬКО крюк (серп). Рукоять остаётся в руке игрока!
            launchHook(level, player, hand, dual);
            if (dual && hand == InteractionHand.MAIN_HAND) {
                launchHook(level, player, InteractionHand.OFF_HAND, true);
            }

            // Короткий кулдаун в воздухе позволяет непрерывно цепляться на элитрах
            player.getCooldowns().addCooldown(this, player.isFallFlying() ? 4 : 10);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 0.9F, 1.35F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void launchHook(Level level, Player player, InteractionHand hand, boolean dual) {
        KusarigamaHookEntity hook = new KusarigamaHookEntity(level, player, hand == InteractionHand.OFF_HAND, dual);
        Vec3 look = player.getLookAngle().normalize();

        // КЛЮЧЕВОЕ ИСПРАВЛЕНИЕ ЭЛИТР:
        // Крюк наследует скорость игрока и всегда летит минимум в 2.2 раза быстрее + рывок вперед,
        // поэтому он НИКОГДА не остаётся позади при полёте на элитрах.
        double playerSpeed = player.getDeltaMovement().length();
        double hookSpeed = player.isFallFlying()
                ? Math.max(4.5D, playerSpeed * 2.2D + 2.8D)
                : (dual ? 3.4D : 2.8D);

        Vec3 velocity = look.scale(hookSpeed).add(player.getDeltaMovement().scale(0.85D));
        hook.setDeltaMovement(velocity);
        hook.setPos(player.getX() + look.x * 0.9D, player.getEyeY() - 0.15D + look.y * 0.6D, player.getZ() + look.z * 0.9D);
        level.addFreshEntity(hook);
    }
}
