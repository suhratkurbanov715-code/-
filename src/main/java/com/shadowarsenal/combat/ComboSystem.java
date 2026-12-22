package com.shadowarsenal.combat;

import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ComboSystem {
    private record State(String weapon, int step, long lastTick) {}
    private static final Map<UUID, State> STATES = new HashMap<>();

    public static int advance(Player player, String weaponId, int maxStages) {
        long now = player.level().getGameTime();
        State prev = STATES.get(player.getUUID());
        int nextStep = 1;
        if (prev != null && prev.weapon.equals(weaponId) && (now - prev.lastTick) <= 22L) {
            nextStep = (prev.step % maxStages) + 1;
        }
        STATES.put(player.getUUID(), new State(weaponId, nextStep, now));
        return nextStep;
    }
}
