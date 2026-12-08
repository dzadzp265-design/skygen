package com.skygen.api;

import com.skygen.Generator;
import com.skygen.SkyGenPlugin;
import com.skygen.rank.Rank;
import org.bukkit.entity.Player;

import java.util.Collection;

public class SkyGenAPI {

    private final SkyGenPlugin plugin;

    public SkyGenAPI(SkyGenPlugin plugin) {
        this.plugin = plugin;
    }

    public Generator getGenerator(String name) {
        return plugin.getGeneratorManager().getGenerator(name);
    }

    public Collection<Generator> getAllGenerators() {
        return plugin.getGeneratorManager().getAllGenerators();
    }

    public int getPlayerGeneratorCount(Player player) {
        return plugin.getGeneratorManager().countPlayerGenerators(player);
    }

    public Rank.Level getPlayerRank(Player player) {
        return plugin.getRankManager().getRank(player);
    }
}
