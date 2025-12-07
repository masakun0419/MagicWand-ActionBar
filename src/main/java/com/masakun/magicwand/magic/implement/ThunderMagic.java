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

public class ThunderMagic implements Magic {

    @Override
    public MagicType getType() {
        return MagicType.THUNDER;
    }

    @Override
    public void cast(Player caster) {
        MagicWandPlugin plugin = MagicWandPlugin.getInstance();
        FileConfiguration config = plugin.getConfig();

        int damage = config.getInt("magic.thunder.damage", 8);
        int radius = config.getInt("magic.thunder.radius", 10);
        int particleDensity = config.getInt("magic.thunder.particle_density", 30);

        World world = caster.getWorld();
        Location center = caster.getLocation();

        int hitCount = 0;

        for (Entity e : world.getNearbyEntities(center, radius, radius, radius)) {
            if (!(e instanceof LivingEntity living)) continue;
            if (living instanceof Player) continue; // 敵 = 非プレイヤー
            if (living.equals(caster)) continue;

            Location loc = living.getLocation();
            world.strikeLightningEffect(loc);
            living.damage(damage, caster);

            world.spawnParticle(Particle.ELECTRIC_SPARK, loc.add(0, 1, 0),
                    particleDensity, 0.5, 0.5, 0.5, 0.2);

            hitCount++;
        }

        if (hitCount == 0) {
            caster.sendActionBar(
                    Component.text("サンダー: 範囲内に敵がいません。", NamedTextColor.YELLOW)
            );
        } else {
            caster.sendActionBar(
                    Component.text("サンダー命中: ", NamedTextColor.AQUA)
                             .append(Component.text(hitCount + " 体", NamedTextColor.GOLD))
            );
        }

        world.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
    }
}
