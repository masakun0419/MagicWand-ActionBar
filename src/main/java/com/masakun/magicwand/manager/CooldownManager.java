package com.masakun.magicwand.manager;

import com.masakun.magicwand.MagicWandPlugin;
import com.masakun.magicwand.magic.MagicType;
import org.bukkit.entity.Player;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final MagicWandPlugin plugin;

    private final Map<UUID, Map<MagicType, Long>> cooldowns = new HashMap<>();

    public CooldownManager(MagicWandPlugin plugin) {
        this.plugin = plugin;
    }

    private long getCooldownMillis(MagicType type) {
        switch (type) {
            case METEOR:
                return plugin.getConfig().getLong("magic.meteor.cooldown", 20000L);
            case THUNDER:
                return plugin.getConfig().getLong("magic.thunder.cooldown", 10000L);
            case WATERBALL:
                return plugin.getConfig().getLong("magic.waterball.cooldown", 3000L);
            case FIREBALL:
                return plugin.getConfig().getLong("magic.fireball.cooldown", 3000L);
            case RANDOM_BUFF:
                return plugin.getConfig().getLong("magic.random_buff.cooldown", 30000L);
            case HEAL:
                return plugin.getConfig().getLong("magic.heal.cooldown", 15000L);
            default:
                return 5000L;
        }
    }

    public boolean isOnCooldown(Player player, MagicType type) {
        UUID uuid = player.getUniqueId();
        Map<MagicType, Long> playerMap = cooldowns.get(uuid);
        if (playerMap == null) return false;

        Long expireAt = playerMap.get(type);
        if (expireAt == null) return false;

        return System.currentTimeMillis() < expireAt;
    }

    public long getRemainingMillis(Player player, MagicType type) {
        UUID uuid = player.getUniqueId();
        Map<MagicType, Long> playerMap = cooldowns.get(uuid);
        if (playerMap == null) return 0;

        Long expireAt = playerMap.get(type);
        if (expireAt == null) return 0;

        long remaining = expireAt - System.currentTimeMillis();
        return Math.max(remaining, 0);
    }

    public void setOnCooldown(Player player, MagicType type) {
        UUID uuid = player.getUniqueId();
        long base = getCooldownMillis(type);
        long expireAt = System.currentTimeMillis() + base;

        cooldowns
                .computeIfAbsent(uuid, k -> new EnumMap<>(MagicType.class))
                .put(type, expireAt);
    }
}
