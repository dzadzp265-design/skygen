package com.skygen.gui;

import com.skygen.SkyGenPlugin;
import com.skygen.economy.VaultHook;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.List;

public class ShopGUI implements Listener {
    private final SkyGenPlugin plugin;
    private final Player player;
    private final Inventory inventory;
    private record ShopEntry(String name, Material material, int cooldown, int amount, double price) {}

    private final List<ShopEntry> entries = List.of(
        new ShopEntry("iron_gen", Material.IRON_INGOT, 120, 1, 500),
        new ShopEntry("gold_gen", Material.GOLD_INGOT, 90, 1, 1500),
        new ShopEntry("diamond_gen", Material.DIAMOND, 60, 1, 5000),
        new ShopEntry("emerald_gen", Material.EMERALD, 45, 2, 10000),
        new ShopEntry("netherite_gen", Material.NETHERITE_INGOT, 30, 1, 50000)
    );

    public ShopGUI(SkyGenPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.inventory = Bukkit.createInventory(null, 27, "§6SkyGen Shop");
        fill();
    }

    private void fill() {
        inventory.clear();
        double discount = plugin.getRankManager().getShopDiscount(player);
        for (int i = 0; i < entries.size() && i < 27; i++) {
            ShopEntry e = entries.get(i);
            double finalPrice = e.price() * (1 - discount);
            ItemStack icon = new ItemStack(e.material());
            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName("§e" + e.name());
            List<String> lore = new ArrayList<>();
            lore.add("§7Cooldown: §f" + e.cooldown() + "s");
            lore.add("§7Ilość: §f" + e.amount());
            lore.add("§6Cena: §e$" + String.format("%,.0f", finalPrice));
            meta.setLore(lore);
            icon.setItemMeta(meta);
            inventory.setItem(i, icon);
        }
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName("§cZamknij");
        close.setItemMeta(cm);
        inventory.setItem(26, close);
    }

    public void open() {
        Bukkit.getPluginManager().registerEvents(this, plugin);
        player.openInventory(inventory);
        Bukkit.getScheduler().runTaskLater(plugin, () -> Bukkit.getPluginManager().unregisterListeners(this), 20L * 30);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getInventory() != inventory) return;
        event.setCancelled(true);
        if (event.getClickedInventory() != inventory) return;
        if (event.getSlot() == 26) { player.closeInventory(); return; }
        ItemStack clicked = inventory.getItem(event.getSlot());
        if (clicked == null || clicked.getType() == Material.AIR) return;
        String name = clicked.getItemMeta().getDisplayName().replace("§e", "");
        ShopEntry entry = entries.stream().filter(e -> e.name().equals(name)).findFirst().orElse(null);
        if (entry == null || !VaultHook.isEnabled()) return;
        double finalPrice = entry.price() * (1 - plugin.getRankManager().getShopDiscount(player));
        if (!VaultHook.hasMoney(player, finalPrice)) { player.sendMessage(plugin.prefix() + "§cBrak środków!"); return; }
        VaultHook.withdraw(player, finalPrice);
        String uniqueName = name + "_" + player.getUniqueId().toString().substring(0, 8);
        plugin.getGeneratorManager().createGenerator(uniqueName, entry.material(), entry.cooldown(), entry.amount(), false, player.getLocation());
        player.sendMessage(plugin.prefix() + "§aKupiono: §e" + entry.name());
    }
}
