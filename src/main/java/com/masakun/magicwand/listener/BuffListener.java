package com.masakun.magicwand.listener;

import com.masakun.magicwand.magic.Magic;
import com.masakun.magicwand.magic.MagicType;
import com.masakun.magicwand.manager.CooldownManager;
import com.masakun.magicwand.manager.WandManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;

public class BuffListener implements Listener {

    private final WandManager wandManager;
    private final CooldownManager cooldownManager;

    public BuffListener(WandManager wandManager, CooldownManager cooldownManager) {
        this.wandManager = wandManager;
        this.cooldownManager = cooldownManager;
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Entity clicked = event.getRightClicked();

        if (!(clicked instanceof Player target)) {
            return; // ランダムバフはプレイヤーのみ
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (!wandManager.isMagicWand(item)) {
            return;
        }

        MagicType type = wandManager.getMagicType(item);
        if (type != MagicType.RANDOM_BUFF) {
            return;
        }

        if (cooldownManager.isOnCooldown(player, type)) {
            long remaining = cooldownManager.getRemainingMillis(player, type);
            double sec = remaining / 1000.0;
            player.sendActionBar(
                    Component.text("クールタイム中: ", NamedTextColor.RED)
                             .append(Component.text(String.format("%.1f", sec) + " 秒", NamedTextColor.YELLOW))
            );
            return;
        }

        Magic magic = wandManager.getMagic(type);
        if (magic == null) return;

        event.setCancelled(true);

        cooldownManager.setOnCooldown(player, type);
        magic.castOnEntity(player, target);
    }
}
