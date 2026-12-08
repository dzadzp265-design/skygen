package com.skygen.nbt;

import com.skygen.Generator;
import com.skygen.SkyGenPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class CustomItemFactory {

    private static final NamespacedKey KEY = new NamespacedKey(SkyGenPlugin.getInstance(), "skygen_generator");

    public static ItemStack createGeneratorItem(Generator gen) {
        ItemStack item = new ItemStack(gen.getMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§bGenerator: §e" + gen.getName());
            meta.setLore(List.of(
                "§7Surowiec: §f" + gen.getMaterial().name(),
                "§7Cooldown: §f" + gen.getCooldown() + "s",
                "§7Ilość: §f" + gen.getAmount(),
                "§8Postaw blok, aby aktywować"
            ));
            meta.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, gen.getName());
            item.setItemMeta(meta);
        }
        return item;
    }

    public static String getGeneratorName(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        return meta.getPersistentDataContainer().get(KEY, PersistentDataType.STRING);
    }
}
