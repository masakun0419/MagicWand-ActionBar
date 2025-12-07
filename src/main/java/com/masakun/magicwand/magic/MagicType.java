package com.masakun.magicwand.magic;

public enum MagicType {
    METEOR("メテオ"),
    THUNDER("サンダー"),
    WATERBALL("ウォーターボール"),
    FIREBALL("ファイヤーボール"),
    RANDOM_BUFF("ランダムバフ"),
    HEAL("ヒール");

    private final String displayName;

    MagicType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
