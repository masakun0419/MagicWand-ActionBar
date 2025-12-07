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

public class MeteorMagic implements Magic {

    @Override
    public MagicType getType() {
        return MagicType.METEOR;
    }

    @Override
    public void cast(Player caster) {
        MagicWandPlugin plugin = MagicWandPlugin.getInstance();
        FileConfiguration config = plugin.getConfig();

        int damage = config.getInt("magic.meteor.damage", 12);
        int radius = config.getInt("magic.meteor.radius", 5);
        int distance = config.getInt("magic.meteor.distance", 15);
        int fireTicks = config.getInt("magic.meteor.fire_ticks", 100);
        int particleDensity = config.getInt("magic.meteor.particle_density", 20);

        World world = caster.getWorld();

        Location eye = caster.getEyeLocation();
        Vector dir = eye.getDirection().normalize();

        Location target = eye.clone().add(dir.multiply(distance));

        for (int i = 0; i < 15; i++) {
            Location loc = target.clone().add(0, 10 - i * 0.7, 0);
            world.spawnParticle(Particle.FLAME, loc, particleDensity, 0.5, 0.5, 0.5, 0.01);
            world.spawnParticle(Particle.SMOKE_LARGE, loc, particleDensity / 2, 0.5, 0.5, 0.5, 0.01);
        }

        world.playSound(target, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.8f);
        world.spawnParticle(Particle.EXPLOSION_LARGE, target, 5, 1.5, 1.5, 1.5, 0.1);
        world.spawnParticle(Particle.LAVA, target, 30, 1.0, 1.0, 1.0, 0.02);

        int hitCount = 0;
        for (Entity e : world.getNearbyEntities(target, radius, radius, radius)) {
            if (e instanceof LivingEntity living) {
                if (living.equals(caster)) continue;
                if (living instanceof Player) continue; // 敵 = 非プレイヤー

                living.damage(damage, caster);
                living.setFireTicks(fireTicks);
                world.spawnParticle(Particle.FLAME, living.getLocation().add(0, 1, 0),
                        particleDensity, 0.5, 0.5, 0.5, 0.01);
                hitCount++;
            }
        }

        if (hitCount == 0) {
            caster.sendActionBar(
                    Component.text("メテオ: 範囲内に敵がいません。", NamedTextColor.YELLOW)
            );
        } else {
            caster.sendActionBar(
                    Component.text("メテオ命中: ", NamedTextColor.GOLD)
                             .append(Component.text(hitCount + " 体", NamedTextColor.RED))
            );
        }
    }
}
