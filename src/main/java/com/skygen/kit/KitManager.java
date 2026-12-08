package com.skygen.kit;

import com.skygen.SkyGenPlugin;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class KitManager {

    private final SkyGenPlugin plugin;
    private final Map<String, Kit> kits = new ConcurrentHashMap<>();
    private final Map<UUID, Map<String, Long>> lastUsed = new ConcurrentHashMap<>();
    private final File kitsFile;

    public KitManager(SkyGenPlugin plugin) {
        this.plugin = plugin;
        this.kitsFile = new File(plugin.getDataFolder(), "kits.yml");
    }

    public void loadKits() {
        kits.clear();
        if (!kitsFile.exists()) {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.set("starter.name", "Starter");
            yaml.set("starter.cooldown", 3600);
            yaml.set("starter.permission", "skygen.kit.starter");
            yaml.set("starter.items.0.type", "DIAMOND_SWORD");
            yaml.set("starter.items.0.amount", 1);
            yaml.set("starter.items.1.type", "BREAD");
            yaml.set("starter.items.1.amount", 16);
            yaml.set("starter.items.2.type", "ARROW");
            yaml.set("starter.items.2.amount", 32);
            try { yaml.save(kitsFile); } catch (Exception ignored) {}
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(kitsFile);
        for (String key : yaml.getKeys(false)) {
            String path = key + ".";
            long cooldown = yaml.getLong(path + "cooldown", 3600) * 1000L;
            String perm = yaml.getString(path + "permission", "skygen.kit." + key);
            List<ItemStack> items = new ArrayList<>();
            int i = 0;
            while (yaml.isSet(path + "items." + i + ".type")) {
                Material mat = Material.matchMaterial(yaml.getString(path + "items." + i + ".type", ""));
                int amount = yaml.getInt(path + "items." + i + ".amount", 1);
                if (mat != null) items.add(new ItemStack(mat, amount));
                i++;
            }
            kits.put(key, new Kit(key, items, cooldown, perm));
        }
        plugin.getLogger().info("Załadowano " + kits.size() + " kitów.");
    }

    public boolean canUse(Player player, Kit kit) {
        if (!player.hasPermission(kit.getPermission())) return false;
        double multiplier = plugin.getRankManager().getKitCooldownMultiplier(player);
        long effectiveCooldown = (long)(kit.getCooldownMs() * multiplier);
        Map<String, Long> playerKits = lastUsed.get(player.getUniqueId());
        if (playerKits == null) return true;
        Long last = playerKits.get(kit.getName());
        if (last == null) return true;
        return System.currentTimeMillis() - last >= effectiveCooldown;
    }

    public void use(Player player, Kit kit) {
        for (ItemStack item : kit.getItems()) {
            var leftover = player.getInventory().addItem(item.clone());
            for (ItemStack drop : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
        lastUsed.computeIfAbsent(player.getUniqueId(), k -> new ConcurrentHashMap<>())
                .put(kit.getName(), System.currentTimeMillis());
    }

    public long getRemaining(Player player, Kit kit) {
        double multiplier = plugin.getRankManager().getKitCooldownMultiplier(player);
        long effectiveCooldown = (long)(kit.getCooldownMs() * multiplier);
        Map<String, Long> playerKits = lastUsed.get(player.getUniqueId());
        if (playerKits == null) return 0;
        Long last = playerKits.get(kit.getName());
        if (last == null) return 0;
        return Math.max(0, (effectiveCooldown - (System.currentTimeMillis() - last)) / 1000);
    }

    public Collection<Kit> getAllKits() { return kits.values(); }
    public Kit getKit(String name) { return kits.get(name); }
}
