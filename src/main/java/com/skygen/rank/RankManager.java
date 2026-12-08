package com.skygen.rank;

import com.skygen.SkyGenPlugin;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RankManager {

    private final SkyGenPlugin plugin;
    private final Map<UUID, Rank.Level> playerRanks = new ConcurrentHashMap<>();
    private final File ranksFile;

    public RankManager(SkyGenPlugin plugin) {
        this.plugin = plugin;
        this.ranksFile = new File(plugin.getDataFolder(), "ranks.yml");
    }

    public void loadRanks() {
        playerRanks.clear();
        if (!ranksFile.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(ranksFile);
        for (String key : yaml.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                Rank.Level level = Rank.Level.valueOf(yaml.getString(key, "DEFAULT"));
                playerRanks.put(uuid, level);
            } catch (IllegalArgumentException ignored) {}
        }
        plugin.getLogger().info("Załadowano " + playerRanks.size() + " rang graczy.");
    }

    public void saveRanks() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<UUID, Rank.Level> entry : playerRanks.entrySet()) {
            yaml.set(entry.getKey().toString(), entry.getValue().name());
        }
        try {
            yaml.save(ranksFile);
        } catch (Exception e) {
            plugin.getLogger().severe("Nie udało się zapisać rang: " + e.getMessage());
        }
    }

    public Rank.Level getRank(Player player) {
        return playerRanks.getOrDefault(player.getUniqueId(), Rank.Level.DEFAULT);
    }

    public void setRank(Player player, Rank.Level level) {
        playerRanks.put(player.getUniqueId(), level);
        saveRanks();
    }

    public String getRankPrefix(Player player) {
        return getRank(player).getDisplayName();
    }

    public int getMaxUpgradeLevel(Player player) {
        int configMax = plugin.getConfig().getInt("generator.max-level", 10);
        return Math.max(configMax, getRank(player).getMaxUpgradeLevel());
    }

    public double getShopDiscount(Player player) {
        return getRank(player).getShopDiscount();
    }

    public double getKitCooldownMultiplier(Player player) {
        return getRank(player).getKitCooldownMultiplier();
    }
}
