package com.masakun.magicwand.magic.implement;

import com.masakun.magicwand.MagicWandPlugin;
import com.masakun.magicwand.magic.Magic;
import com.masakun.magicwand.magic.MagicType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class FireBallMagic implements Magic {

    @Override
    public MagicType getType() {
        return MagicType.FIREBALL;
    }

    @Override
    public void cast(Player caster) {
        MagicWandPlugin plugin = MagicWandPlugin.getInstance();
        FileConfiguration config = plugin.getConfig();

        int damage = config.getInt("magic.fireball.damage", 7);
        double maxDistance = config.getDouble("magic.fireball.max_distance", 20.0);
        int fireTicks = config.getInt("magic.fireball.fire_ticks", 80);

        World world = caster.getWorld();
        Location start = caster.getEyeLocation();
        Vector dir = start.getDirection().normalize();

        double step = 0.8;
        boolean hit = false;

        for (double d = 0; d < maxDistance; d += step) {
            Location point = start.clone().add(dir.clone().multiply(d));

            world.spawnParticle(Particle.FLAME, point, 15, 0.2, 0.2, 0.2, 0.01);
            world.spawnParticle(Particle.SMOKE_NORMAL, point, 5, 0.2, 0.2, 0.2, 0.01);

            for (Entity e : world.getNearbyEntities(point, 0.6, 0.6, 0.6)) {
                if (!(e instanceof LivingEntity living)) continue;
                if (living.equals(caster)) continue;

                if (living instanceof Player) continue; // 敵 = 非プレイヤー

                living.damage(damage, caster);
                living.setFireTicks(fireTicks);
                world.playSound(living.getLocation(), Sound.ITEM_FIRECHARGE_USE, 1.0f, 1.0f);

                hit = true;
                break;
            }

            if (hit) break;
        }

        if (!hit) {
            caster.sendActionBar(
                    Component.text("ファイヤーボール: 空しく消えた…", NamedTextColor.RED)
            );
        } else {
            caster.sendActionBar(
                    Component.text("ファイヤーボール命中！", NamedTextColor.RED)
            );
        }
    }
}
