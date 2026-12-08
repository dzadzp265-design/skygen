package com.skygen.listener;

import com.skygen.Generator;
import com.skygen.GeneratorManager;
import com.skygen.SkyGenPlugin;
import com.skygen.nbt.CustomItemFactory;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class GeneratorListener implements Listener {
    private final SkyGenPlugin plugin;
    public GeneratorListener(SkyGenPlugin plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();
        String genName = CustomItemFactory.getGeneratorName(held);
        if (genName == null) return;
        if (!player.hasPermission("skygen.admin")) {
            event.setCancelled(true);
            player.sendMessage(plugin.prefix() + "§cTylko administrator może stawiać generatory!");
            return;
        }
        Block target = event.getClickedBlock();
        if (target == null) {
            Block hit = player.getTargetBlockExact(5);
            if (hit == null) return;
            target = hit;
        }
        GeneratorManager mgr = plugin.getGeneratorManager();
        Generator gen = mgr.getGenerator(genName);
        if (gen == null) return;
        gen.setLocation(target.getLocation().add(0.5, 1, 0.5));
        target.setType(gen.getMaterial());
        if (held.getAmount() > 1) held.setAmount(held.getAmount() - 1);
        else player.getInventory().setItemInMainHand(null);
        mgr.saveGenerators();
        player.sendMessage(plugin.prefix() + "§aPostawiono: §e" + genName);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("skygen.admin")) return;
        for (Generator gen : plugin.getGeneratorManager().getAllGenerators()) {
            if (event.getBlockPlaced().getType() == gen.getMaterial() && gen.getLocation() != null && event.getBlockPlaced().getLocation().distanceSquared(gen.getLocation()) < 2.0) {
                event.setCancelled(true);
                player.sendMessage(plugin.prefix() + "§cNie możesz stawiać bloków generatora!");
                return;
            }
        }
    }
}
