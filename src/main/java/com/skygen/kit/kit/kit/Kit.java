package com.skygen.kit;

import org.bukkit.inventory.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class Kit {
    private final String name;
    private final List<ItemStack> items;
    private final long cooldownMs;
    private final String permission;

    public Kit(String name, List<ItemStack> items, long cooldownMs, String permission) {
        this.name = name;
        this.items = new ArrayList<>(items);
        this.cooldownMs = cooldownMs;
        this.permission = permission;
    }

    public String getName() { return name; }
    public List<ItemStack> getItems() { return new ArrayList<>(items); }
    public long getCooldownMs() { return cooldownMs; }
    public String getPermission() { return permission; }
    public ItemStack getIcon() { return items.isEmpty() ? null : items.get(0).clone(); }
}
