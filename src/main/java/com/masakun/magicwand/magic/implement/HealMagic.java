package com.masakun.magicwand.magic.implement;

import com.masakun.magicwand.MagicWandPlugin;
import com.masakun.magicwand.magic.Magic;
import com.masakun.magicwand.magic.MagicType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class HealMagic implements Magic {

    @Override
    public MagicType getType() {
        return MagicType.HEAL;
    }

    @Override
    public void cast(Player caster) {
        MagicWandPlugin plugin = MagicWandPlugin.getInstance();
        FileConfiguration config = plugin.getConfig();

        double healRatio = config.getDouble("magic.heal.heal_ratio", 0.3);
        double radius = config.getDouble("magic.heal.radius", 10.0);

        int healedCount = 0;

        for (Entity e : caster.getWorld().getNearbyEntities(
                caster.getLocation(), radius, radius, radius)) {

            if (!(e instanceof Player target)) continue;

            double maxHealth = target.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
            double healAmount = maxHealth * healRatio;

            double newHealth = Math.min(maxHealth, target.getHealth() + healAmount);
            target.setHealth(newHealth);

            target.getWorld().spawnParticle(Particle.HEART,
                    target.getLocation().add(0, 1.5, 0),
                    20, 0.5, 0.5, 0.5, 0.01);

            healedCount++;
        }

        if (healedCount == 0) {
            caster.sendActionBar(
                    Component.text("ヒール: 範囲内にプレイヤーがいません。", NamedTextColor.YELLOW)
            );
        } else {
            caster.sendActionBar(
                    Component.text("ヒール成功: ", NamedTextColor.GREEN)
                             .append(Component.text(healedCount + " 人", NamedTextColor.GOLD))
            );
        }
    }
}
