package com.skygen.rank;

import com.skygen.SkyGenPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class RankGUI implements Listener {

    private final SkyGenPlugin plugin;
    private final Player player;
    private final Inventory inventory;

    public RankGUI(SkyGenPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.inventory = Bukkit.createInventory(null, 27, "§dRangi SkyGen");
        fill();
    }

    private void fill() {
        inventory.clear();
        Rank.Level current = plugin.getRankManager().getRank(player);
        Rank.Level[] levels = Rank.Level.values();

        for (int i = 0; i < levels.length && i < 26; i++) {
            Rank.Level lvl = levels[i];
            boolean isCurrent = (lvl == current);
            ItemStack icon = new ItemStack(isCurrent ? Material.NETHER_STAR : Material.PAPER);
            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName(lvl.getDisplayName() + (isCurrent ? " §a(Twoja ranga)" : ""));

            List<String> lore = new ArrayList<>();
            lore.add("§7Maks. poziom generatora: §e" + lvl.getMaxUpgradeLevel());
            lore.add("§7Zniżka w sklepie: §e" + (int)(lvl.getShopDiscount() * 100) + "%");
            lore.add("§7Czas odnowienia kitów: §e" + (int)(lvl.getKitCooldownMultiplier() * 100) + "%");
            meta.setLore(lore);
            icon.setItemMeta(meta);
            inventory.setItem(i + 1, icon);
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
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getInventory() != inventory) return;
        event.setCancelled(true);
        if (event.getClickedInventory() == inventory && event.getSlot() == 26) {
            player.closeInventory();
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory() == inventory) {
            HandlerList.unregisterAll(this);
        }
    }
}
