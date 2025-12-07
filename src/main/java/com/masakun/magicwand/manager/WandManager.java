package com.masakun.magicwand.manager;

import com.masakun.magicwand.MagicWandPlugin;
import com.masakun.magicwand.magic.Magic;
import com.masakun.magicwand.magic.MagicType;
import com.masakun.magicwand.magic.implement.FireBallMagic;
import com.masakun.magicwand.magic.implement.HealMagic;
import com.masakun.magicwand.magic.implement.MeteorMagic;
import com.masakun.magicwand.magic.implement.RandomBuffMagic;
import com.masakun.magicwand.magic.implement.ThunderMagic;
import com.masakun.magicwand.magic.implement.WaterBallMagic;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class WandManager {

    private final MagicWandPlugin plugin;

    // CustomModelData -> MagicType
    private final Map<Integer, MagicType> modelToMagic = new HashMap<>();
    // MagicType -> CustomModelData
    private final Map<MagicType, Integer> magicToModel = new EnumMap<>(MagicType.class);
    // MagicType -> Magic 実装
    private final Map<MagicType, Magic> magicInstances = new EnumMap<>(MagicType.class);

    public WandManager(MagicWandPlugin plugin) {
        this.plugin = plugin;
        registerWands();
        registerMagics();
    }

    private void registerWands() {
        register(MagicType.METEOR,      1001);
        register(MagicType.THUNDER,     1002);
        register(MagicType.WATERBALL,   1003);
        register(MagicType.FIREBALL,    1004);
        register(MagicType.RANDOM_BUFF, 1005);
        register(MagicType.HEAL,        1006);
    }

    private void register(MagicType type, int modelData) {
        modelToMagic.put(modelData, type);
        magicToModel.put(type, modelData);
    }

    private void registerMagics() {
        magicInstances.put(MagicType.METEOR,      new MeteorMagic());
        magicInstances.put(MagicType.THUNDER,     new ThunderMagic());
        magicInstances.put(MagicType.WATERBALL,   new WaterBallMagic());
        magicInstances.put(MagicType.FIREBALL,    new FireBallMagic());
        magicInstances.put(MagicType.RANDOM_BUFF, new RandomBuffMagic());
        magicInstances.put(MagicType.HEAL,        new HealMagic());
    }

    public boolean isMagicWand(ItemStack item) {
        if (item == null || item.getType() != Material.BLAZE_ROD) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasCustomModelData()) return false;
        return modelToMagic.containsKey(meta.getCustomModelData());
    }

    public MagicType getMagicType(ItemStack item) {
        if (!isMagicWand(item)) return null;
        ItemMeta meta = item.getItemMeta();
        Integer model = meta.getCustomModelData();
        return modelToMagic.get(model);
    }

    public Magic getMagic(MagicType type) {
        return magicInstances.get(type);
    }

    public ItemStack createWand(MagicType type) {
        ItemStack item = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        meta.displayName(
                Component.text(type.getDisplayName() + "の杖")
                        .color(NamedTextColor.LIGHT_PURPLE)
        );

        List<Component> lore = new ArrayList<>();
        lore.add(
                Component.text("右クリックで魔法を発動")
                        .color(NamedTextColor.GRAY)
        );
        if (type == MagicType.RANDOM_BUFF) {
            lore.add(
                    Component.text("プレイヤーを右クリックでバフ付与")
                            .color(NamedTextColor.AQUA)
            );
        }

        meta.lore(lore);

        Integer modelData = magicToModel.get(type);
        if (modelData != null) {
            meta.setCustomModelData(modelData);
        }

        item.setItemMeta(meta);
        return item;
    }

    public Collection<MagicType> getAllMagicTypes() {
        return Collections.unmodifiableCollection(magicToModel.keySet());
    }
}
