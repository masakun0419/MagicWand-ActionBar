package com.masakun.magicwand;

import com.masakun.magicwand.command.GiveWandCommand;
import com.masakun.magicwand.listener.BuffListener;
import com.masakun.magicwand.listener.WandUseListener;
import com.masakun.magicwand.manager.CooldownManager;
import com.masakun.magicwand.manager.WandManager;
import org.bukkit.plugin.java.JavaPlugin;

public class MagicWandPlugin extends JavaPlugin {

    private static MagicWandPlugin instance;

    private CooldownManager cooldownManager;
    private WandManager wandManager;

    @Override
    public void onEnable() {
        instance = this;

        // config.yml を jar 内から plugins フォルダに展開（存在しない場合のみ）
        saveDefaultConfig();

        this.cooldownManager = new CooldownManager(this);
        this.wandManager = new WandManager(this);

        // コマンド登録
        if (getCommand("givewand") != null) {
            getCommand("givewand").setExecutor(new GiveWandCommand(wandManager));
        }

        // リスナー登録
        getServer().getPluginManager().registerEvents(
                new WandUseListener(wandManager, cooldownManager), this);
        getServer().getPluginManager().registerEvents(
                new BuffListener(wandManager, cooldownManager), this);

        getLogger().info("MagicWandPlugin enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("MagicWandPlugin disabled.");
    }

    public static MagicWandPlugin getInstance() {
        return instance;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public WandManager getWandManager() {
        return wandManager;
    }
}
