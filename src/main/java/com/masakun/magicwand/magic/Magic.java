package com.masakun.magicwand.magic;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public interface Magic {

    MagicType getType();

    /**
     * キャスター中心の魔法（単体・範囲など）
     */
    void cast(Player caster);

    /**
     * 対象付き魔法（ランダムバフなど）
     */
    default void castOnEntity(Player caster, LivingEntity target) {
        // 必要な魔法だけオーバーライド
    }
}
