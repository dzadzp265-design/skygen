package com.skygen.gui;

import com.skygen.Generator;
import com.skygen.GeneratorManager;
import com.skygen.SkyGenPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.List;

public class GeneratorGUI implements Listener {
    private final SkyGenPlugin plugin;
    private final Player player;
    private final Inventory inventory;

    public GeneratorGUI(SkyGenPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.inventory = Bukkit.createInventory(null, 54, "§bGenerator SkyGen");
        fill();
    }

    private void fill() {
        inventory.clear();
        GeneratorManager mgr = plugin.getGeneratorManager();
        List<Generator> gens = new ArrayList<>(mgr.getAllGenerators());
        for (int i = 0; i < gens.size() && i < 45; i++) {
            Generator gen = gens.get(i);
            ItemStack icon = new ItemStack(gen.getMaterial());
            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName("§e" + gen.getName());
            List<String> lore = new ArrayList<>();
            lore.add("§7Cooldown: §f" + gen.getCooldown() + "s");
            lore.add("§7Ilość: §f" + gen.getAmount());
            lore.add("§7Poziom: §f" + gen.getLevel());
            lore.add("§7Ranga gracza: §f" + plugin.getRankManager().getRankPrefix(player));
            if (gen.getLocation() != null) lore.add("§8LPM -> teleport");
            if (player.hasPermission("skygen.admin")) lore.add("§8PPM -> usuń");
            meta.setLore(lore);
            icon.setItemMeta(meta);
            inventory.setItem(i, icon);
        }
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName("§cZamknij");
        close.setItemMeta(cm);
        inventory.setItem(49, close);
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
        if (event.getSlot() == 49) { player.closeInventory(); return; }
        ItemStack clicked = inventory.getItem(event.getSlot());
        if (clicked == null || clicked.getType() == Material.AIR) return;
        String name = clicked.getItemMeta().getDisplayName().replace("§e", "");
        Generator gen = plugin.getGeneratorManager().getGenerator(name);
        if (gen == null) return;
        if (event.getClick() == ClickType.LEFT && gen.getLocation() != null) {
            player.closeInventory();
            player.teleport(gen.getLocation());
        } else if (event.getClick() == ClickType.RIGHT && player.hasPermission("skygen.admin")) {
            plugin.getGeneratorManager().deleteGenerator(name);
            fill();
        }
    }
}
