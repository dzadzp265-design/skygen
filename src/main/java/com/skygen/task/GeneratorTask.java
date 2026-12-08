package com.skygen.task;

import com.skygen.Generator;
import com.skygen.SkyGenPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class GeneratorTask extends BukkitRunnable {

    private final SkyGenPlugin plugin;

    public GeneratorTask(SkyGenPlugin plugin) {
        this.plugin = plugin;
        long interval = plugin.getConfig().getLong("auto-gen.interval-ticks", 60L);
        this.runTaskTimer(plugin, interval, interval);
    }

    @Override
    public void run() {
        for (Generator gen : plugin.getGeneratorManager().getAllGenerators()) {
            Location loc = gen.getLocation();
            if (loc == null || loc.getWorld() == null) continue;
            if (!loc.getChunk().isLoaded()) continue;
            if (!gen.canGenerate()) continue;

            if (!gen.isDropOffline() && !isAnyOwnerNearbyOrOnline(gen)) {
                continue;
            }

            gen.generate();
            ItemStack drop = new ItemStack(gen.getMaterial(), gen.getAmount());
            loc.getWorld().dropItemNaturally(loc.clone().add(0, 0.5, 0), drop);
        }
    }

    private boolean isAnyOwnerNearbyOrOnline(Generator gen) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (plugin.getGeneratorManager().hasGenerator(player, gen.getName())) {
                return true;
            }
        }
        return false;
    }
}
