package com.skygen.economy;

import com.skygen.SkyGenPlugin;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class VaultHook {

    private static Economy economy = null;

    public static void setup(SkyGenPlugin plugin) {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().warning("Nie znaleziono pluginu Vault! Ekonomia została wyłączona.");
            return;
        }
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            plugin.getLogger().warning("Brak pluginu obsługującego ekonomię (np. EssentialsX)! Ekonomia wyłączona.");
            return;
        }
        economy = rsp.getProvider();
        plugin.getLogger().info("Połączono z ekonomią Vault (" + economy.getName() + ").");
    }

    public static boolean isEnabled() {
        return economy != null;
    }

    public static double getBalance(Player player) {
        return isEnabled() ? economy.getBalance(player) : 0.0;
    }

    public static boolean hasMoney(Player player, double amount) {
        return isEnabled() && economy.has(player, amount);
    }

    public static void withdraw(Player player, double amount) {
        if (isEnabled()) economy.withdrawPlayer(player, amount);
    }

    public static void deposit(Player player, double amount) {
        if (isEnabled()) economy.depositPlayer(player, amount);
    }
}
