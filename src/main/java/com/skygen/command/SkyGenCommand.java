package com.skygen.command;

import com.skygen.Generator;
import com.skygen.GeneratorManager;
import com.skygen.SkyGenPlugin;
import com.skygen.economy.VaultHook;
import com.skygen.gui.GeneratorGUI;
import com.skygen.gui.ShopGUI;
import com.skygen.kit.KitGUI;
import com.skygen.rank.Rank;
import com.skygen.rank.RankGUI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class SkyGenCommand implements CommandExecutor, TabCompleter {

    private final SkyGenPlugin plugin;

    public SkyGenCommand(SkyGenPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(plugin.prefix() + plugin.getConfig().getString("messages.usage", ""));
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "create"   -> handleCreate(sender, args);
            case "teleport" -> handleTeleport(sender, args);
            case "delete"   -> handleDelete(sender, args);
            case "list"     -> handleList(sender);
            case "reload"   -> handleReload(sender);
            case "kit"      -> handleKit(sender);
            case "shop"     -> handleShop(sender);
            case "top"      -> handleTop(sender);
            case "rank"     -> handleRank(sender, args);
            case "upgrade"  -> handleUpgrade(sender, args);
            case "gui"      -> handleGUI(sender);
            default -> sender.sendMessage(plugin.prefix() + plugin.getConfig().getString("messages.usage", ""));
        }
        return true;
    }

    private void handleCreate(CommandSender sender, String[] args) {
        if (!sender.hasPermission("skygen.admin")) {
            sender.sendMessage(plugin.prefix() + plugin.getConfig().getString("messages.admin-only"));
            return;
        }
        if (args.length < 5) {
            sender.sendMessage(plugin.prefix() + "§7Użycie: /skygen create <name> <material> <cooldown> <amount> [dropOffline]");
            return;
        }
        String name = args[1];
        Material material = Material.matchMaterial(args[2]);
        if (material == null) {
            sender.sendMessage(plugin.prefix() + "§cNieznany materiał: " + args[2]);
            return;
        }
        int cooldown = Integer.parseInt(args[3]);
        int amount = Integer.parseInt(args[4]);
        boolean dropOffline = args.length > 5 && Boolean.parseBoolean(args[5]);
        GeneratorManager mgr = plugin.getGeneratorManager();
        if (mgr.createGenerator(name, material, cooldown, amount, dropOffline, null)) {
            sender.sendMessage(plugin.prefix() + "§aUtworzono: §e" + name + "§a (§e" + material + "§a, cd: §e" + cooldown + "s§a)");
        } else {
            sender.sendMessage(plugin.prefix() + "§cGenerator '" + name + "' już istnieje.");
        }
    }

    private void handleTeleport(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) { sender.sendMessage(plugin.prefix() + "§cTylko gracz."); return; }
        if (args.length < 2) { sender.sendMessage(plugin.prefix() + "§7Użycie: /skygen teleport <generator>"); return; }
        Generator gen = plugin.getGeneratorManager().getGenerator(args[1]);
        if (gen == null) { sender.sendMessage(plugin.prefix() + "§cNie znaleziono: §e" + args[1]); return; }
        if (gen.getLocation() == null) { sender.sendMessage(plugin.prefix() + "§cGenerator nie ma lokalizacji."); return; }
        player.teleport(gen.getLocation());
        sender.sendMessage(plugin.prefix() + "§aTeleportowano do: §e" + gen.getName());
    }

    private void handleDelete(CommandSender sender, String[] args) {
        if (!sender.hasPermission("skygen.admin")) {
            sender.sendMessage(plugin.prefix() + plugin.getConfig().getString("messages.admin-only"));
            return;
        }
        if (args.length < 2) { sender.sendMessage(plugin.prefix() + "§7Użycie: /skygen delete <generator>"); return; }
        if (plugin.getGeneratorManager().deleteGenerator(args[1])) {
            sender.sendMessage(plugin.prefix() + "§cUsunięto: §e" + args[1]);
        } else {
            sender.sendMessage(plugin.prefix() + "§cNie znaleziono: §e" + args[1]);
        }
    }

    private void handleList(CommandSender sender) {
        var gens = plugin.getGeneratorManager().getAllGenerators();
        sender.sendMessage(plugin.prefix() + "§bGeneratory (§e" + gens.size() + "§b):");
        for (Generator gen : gens) {
            sender.sendMessage(plugin.prefix() + "§e- " + gen.getName() + " §7(" + gen.getMaterial() + ", cd: " + gen.getCooldown() + "s, lvl: " + gen.getLevel() + ")");
        }
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("skygen.admin")) {
            sender.sendMessage(plugin.prefix() + plugin.getConfig().getString("messages.admin-only"));
            return;
        }
        plugin.reloadConfig();
        plugin.getGeneratorManager().loadGenerators();
        plugin.getKitManager().loadKits();
        plugin.getRankManager().loadRanks();
        sender.sendMessage(plugin.prefix() + "§aPrzeładowano konfigurację.");
    }

    private void handleKit(CommandSender sender) {
        if (!(sender instanceof Player player)) return;
        new KitGUI(plugin, player).open();
    }

    private void handleShop(CommandSender sender) {
        if (!(sender instanceof Player player)) return;
        if (!player.hasPermission("skygen.shop")) {
            sender.sendMessage(plugin.prefix() + plugin.getConfig().getString("messages.no-permission"));
            return;
        }
        new ShopGUI(plugin, player).open();
    }

    private void handleTop(CommandSender sender) {
        if (!(sender instanceof Player player)) return;
        plugin.getLeaderboard().sendTop(player, 10);
    }

    private void handleRank(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (args.length < 2) { new RankGUI(plugin, player).open(); return; }
        if (!sender.hasPermission("skygen.rank")) {
            sender.sendMessage(plugin.prefix() + plugin.getConfig().getString("messages.admin-only"));
            return;
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) { sender.sendMessage(plugin.prefix() + "§cGracz nie jest online."); return; }
        if (args.length < 3) {
            sender.sendMessage(plugin.prefix() + "§7Użycie: /skygen rank <gracz> <DEFAULT|VIP|MVP|ELITE|LEGEND|ADMIN>");
            return;
        }
        try {
            Rank.Level newRank = Rank.Level.valueOf(args[2].toUpperCase(Locale.ROOT));
            plugin.getRankManager().setRank(target, newRank);
            sender.sendMessage(plugin.prefix() + "§aRanga §e" + target.getName() + "§a → §e" + newRank.getDisplayName());
            target.sendMessage(plugin.prefix() + "§aTwoja nowa ranga: §e" + newRank.getDisplayName());
        } catch (IllegalArgumentException e) {
            sender.sendMessage(plugin.prefix() + "§cNieznana ranga.");
        }
    }

    private void handleUpgrade(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return;
        if (args.length < 2) { sender.sendMessage(plugin.prefix() + "§7Użycie: /skygen upgrade <generator>"); return; }
        if (!VaultHook.isEnabled()) { sender.sendMessage(plugin.prefix() + "§cEkonomia niedostępna (brak Vaulta)."); return; }
        Generator gen = plugin.getGeneratorManager().getGenerator(args[1]);
        if (gen == null) { sender.sendMessage(plugin.prefix() + "§cNie znaleziono generatora."); return; }
        int maxLevel = plugin.getRankManager().getMaxUpgradeLevel(player);
        if (!gen.canUpgrade(maxLevel)) {
            sender.sendMessage(plugin.prefix() + "§cOsiągnięto maksymalny poziom ulepszenia (" + maxLevel + ").");
            return;
        }
        double cost = gen.getUpgradeCost();
        if (!VaultHook.hasMoney(player, cost)) {
            sender.sendMessage(plugin.prefix() + "§cBrak środków! Koszt: §e$" + String.format("%,.0f", cost));
            return;
        }
        VaultHook.withdraw(player, cost);
        gen.upgrade();
        plugin.getGeneratorManager().saveGenerators();
        sender.sendMessage(plugin.prefix() + "§aUlepszono §e" + gen.getName() + " §ado poziomu §e" + gen.getLevel() + "§a!");
    }

    private void handleGUI(CommandSender sender) {
        if (!(sender instanceof Player player)) return;
        new GeneratorGUI(plugin, player).open();
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return Arrays.asList("create", "teleport", "delete", "list", "reload", "kit", "shop", "top", "rank", "upgrade", "gui");
        if (args.length == 2 && Arrays.asList("teleport", "delete", "upgrade").contains(args[0].toLowerCase(Locale.ROOT))) {
            List<String> names = new ArrayList<>();
            for (Generator g : plugin.getGeneratorManager().getAllGenerators()) names.add(g.getName());
            return names;
        }
        return new ArrayList<>();
    }
}
