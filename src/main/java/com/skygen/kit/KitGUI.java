package com.skygen.kit;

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

public class KitGUI implements Listener {

    private final SkyGenPlugin plugin;
    private final Player player;
    private final Inventory inventory;

    public KitGUI(SkyGenPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.inventory = Bukkit.createInventory(null, 27, "§aZestawy SkyGen");
        fill();
    }

    private void fill() {
        inventory.clear();
        KitManager mgr = plugin.getKitManager();
        List<Kit> kits = new ArrayList<>(mgr.getAllKits());

        for (int i = 0; i < kits.size() && i < 26; i++) {
            Kit kit = kits.get(i);
            ItemStack icon = kit.getIcon() != null ? kit.getIcon() : new ItemStack(Material.CHEST);
            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName("§e" + kit.getName());

            List<String> lore = new ArrayList<>();
            if (!player.hasPermission(kit.getPermission())) {
                lore.add("§cBrak uprawnień do tego zestawu!");
            } else if (mgr.canUse(player, kit)) {
                lore.add("§aStatus: §fGotowy do odebrania!");
                lore.add("§8LPM → odbierz zestaw");
            } else {
                long rem = mgr.getRemaining(player, kit);
                lore.add("§cDostępny za: §f" + rem + "s");
            }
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
        KitManager mgr = plugin.getKitManager();
        Kit kit = mgr.getKit(name);
        if (kit == null) return;

        if (!player.hasPermission(kit.getPermission())) {
            player.sendMessage(plugin.prefix() + "§cNie masz uprawnień do tego zestawu!");
            return;
        }

        if (!mgr.canUse(player, kit)) {
            long rem = mgr.getRemaining(player, kit);
            player.sendMessage(plugin.prefix() + "§cMusisz poczekać jeszcze §e" + rem + "s§c!");
            return;
        }

        mgr.use(player, kit);
        player.sendMessage(plugin.prefix() + "§aOdebrano zestaw: §e" + kit.getName());
        player.closeInventory();
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory() == inventory) {
            HandlerList.unregisterAll(this);
        }
    }
}
