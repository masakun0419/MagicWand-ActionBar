package com.masakun.magicwand.command;

import com.masakun.magicwand.magic.MagicType;
import com.masakun.magicwand.manager.WandManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GiveWandCommand implements CommandExecutor {

    private final WandManager wandManager;

    public GiveWandCommand(WandManager wandManager) {
        this.wandManager = wandManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!sender.hasPermission("magicwand.give")) {
            sender.sendMessage(Component.text("権限がありません。", NamedTextColor.RED));
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(Component.text("使い方: /givewand <magic|ALL> [player]", NamedTextColor.YELLOW));
            return true;
        }

        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(Component.text("プレイヤーが見つかりません。", NamedTextColor.RED));
                return true;
            }
        } else {
            if (!(sender instanceof Player)) {
                sender.sendMessage(Component.text("コンソールからはプレイヤーを指定してください。", NamedTextColor.RED));
                return true;
            }
            target = (Player) sender;
        }

        String magicArg = args[0].toUpperCase();

        if (magicArg.equals("ALL")) {
            for (MagicType type : wandManager.getAllMagicTypes()) {
                target.getInventory().addItem(wandManager.createWand(type));
            }
            sender.sendMessage(
                    Component.text("全ての魔法の杖を ", NamedTextColor.GREEN)
                             .append(Component.text(target.getName(), NamedTextColor.AQUA))
                             .append(Component.text(" に付与しました。", NamedTextColor.GREEN))
            );
            return true;
        }

        MagicType type;
        try {
            type = MagicType.valueOf(magicArg);
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Component.text("不明な魔法タイプです。", NamedTextColor.RED));
            sender.sendMessage(
                    Component.text("例: METEOR, THUNDER, WATERBALL, FIREBALL, RANDOM_BUFF, HEAL, ALL", NamedTextColor.YELLOW)
            );
            return true;
        }

        target.getInventory().addItem(wandManager.createWand(type));
        sender.sendMessage(
                Component.text(type.getDisplayName() + "の杖を ", NamedTextColor.GREEN)
                         .append(Component.text(target.getName(), NamedTextColor.AQUA))
                         .append(Component.text(" に付与しました。", NamedTextColor.GREEN))
        );
        return true;
    }
}
