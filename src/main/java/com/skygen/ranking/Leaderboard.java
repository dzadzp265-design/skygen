package com.skygen.ranking;

import com.skygen.SkyGenPlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Leaderboard {

    private final SkyGenPlugin plugin;

    public Leaderboard(SkyGenPlugin plugin) {
        this.plugin = plugin;
    }

    public void sendTop(Player viewer, int limit) {
        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        online.sort(Comparator.comparingInt((Player p) -> plugin.getGeneratorManager().countPlayerGenerators(p)).reversed());

        viewer.sendMessage(plugin.prefix() + "§b§lTOP " + limit + " Graczy (Liczba generatorów):");
        if (online.isEmpty()) {
            viewer.sendMessage(plugin.prefix() + "§7Brak graczy do wyświetlenia.");
            return;
        }

        for (int i = 0; i < Math.min(limit, online.size()); i++) {
            Player target = online.get(i);
            int count = plugin.getGeneratorManager().countPlayerGenerators(target);
            String rankPrefix = plugin.getRankManager().getRankPrefix(target);
            viewer.sendMessage("§e#" + (i + 1) + " " + rankPrefix + " §f" + target.getName() + " §7- §b" + count + " gen.");
        }
    }
}
