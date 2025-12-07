package com.masakun.magicwand.magic.implement;

import com.masakun.magicwand.MagicWandPlugin;
import com.masakun.magicwand.magic.Magic;
import com.masakun.magicwand.magic.MagicType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Particle;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RandomBuffMagic implements Magic {

    private static final List<PotionEffectType> BUFFS = Arrays.asList(
            PotionEffectType.SPEED,
            PotionEffectType.FAST_DIGGING,      // HASTE
            PotionEffectType.INCREASE_DAMAGE,   // STRENGTH
            PotionEffectType.REGENERATION,
            PotionEffectType.DAMAGE_RESISTANCE,
            PotionEffectType.ABSORPTION,
            PotionEffectType.FIRE_RESISTANCE
    );

    @Override
    public MagicType getType() {
        return MagicType.RANDOM_BUFF;
    }

    @Override
    public void cast(Player caster) {
        // ここでは使わない（castOnEntityのみ）
    }

    @Override
    public void castOnEntity(Player caster, LivingEntity target) {
        if (!(target instanceof Player player)) {
            caster.sendMessage(
                    Component.text("このバフはプレイヤーにのみ使用できます。", NamedTextColor.YELLOW)
            );
            return;
        }

        MagicWandPlugin plugin = MagicWandPlugin.getInstance();
        FileConfiguration config = plugin.getConfig();
        int durationSeconds = config.getInt("magic.random_buff.duration_seconds", 180);

        PotionEffectType type = BUFFS.get(
                ThreadLocalRandom.current().nextInt(BUFFS.size())
        );

        int durationTicks = 20 * durationSeconds;
        int amplifier = 0; // レベル1

        player.addPotionEffect(
                new PotionEffect(type, durationTicks, amplifier, false, true, true)
        );

        player.getWorld().spawnParticle(Particle.END_ROD,
                player.getLocation().add(0, 1, 0),
                40, 0.8, 1.0, 0.8, 0.05);

        caster.sendActionBar(
                Component.text(player.getName() + " にランダムバフ付与 (", NamedTextColor.AQUA)
                         .append(Component.text(type.getKey().getKey(), NamedTextColor.GOLD))
                         .append(Component.text(")", NamedTextColor.AQUA))
        );

        if (!player.equals(caster)) {
            player.sendMessage(
                    Component.text(caster.getName() + " からランダムバフが付与されました！", NamedTextColor.AQUA)
            );
        }
    }
}
