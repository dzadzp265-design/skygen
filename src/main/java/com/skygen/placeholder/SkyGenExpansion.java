package com.skygen.placeholder;

import com.skygen.SkyGenPlugin;
import com.skygen.economy.VaultHook;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SkyGenExpansion extends PlaceholderExpansion {

    private final SkyGenPlugin plugin;

    public SkyGenExpansion(SkyGenPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() { return "skygen"; }

    @Override
    public @NotNull String getAuthor() { return "You"; }

    @Override
    public @NotNull String getVersion() { return plugin.getDescription().getVersion(); }

    @Override
    public boolean persist() { return true; }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) return "";

        return switch (params.toLowerCase()) {
            case "rank" -> plugin.getRankManager().getRankPrefix(player);
            case "generators" -> String.valueOf(plugin.getGeneratorManager().countPlayerGenerators(player));
            case "balance" -> String.format("%,.0f", VaultHook.getBalance(player));
            case "discount" -> (int)(plugin.getRankManager().getShopDiscount(player) * 100) + "%";
            default -> null;
        };
    }
}
