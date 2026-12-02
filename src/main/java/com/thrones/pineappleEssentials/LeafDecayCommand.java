package com.thrones.pineappleEssentials;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LeafDecayCommand implements CommandExecutor, TabCompleter {
    private static final List<String> MODES = List.of("insta", "fast", "normal", "off");

    private final Main plugin;

    public LeafDecayCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        String current = plugin.getConfig().getString("leaf-decay-mode", "normal");

        if (args.length == 0) {
            sender.sendMessage(ChatColor.GRAY + "Decaimento de folhas: " + ChatColor.GREEN + current);
            sender.sendMessage(ChatColor.GRAY + "Uso: /leafdecay <insta|fast|normal|off>");
            return true;
        }

        String mode = args[0].toLowerCase();
        if (!MODES.contains(mode)) {
            sender.sendMessage(ChatColor.RED + "Modo inválido. Use: insta, fast, normal ou off.");
            return true;
        }

        plugin.getConfig().set("leaf-decay-mode", mode);
        plugin.saveConfig();
        sender.sendMessage(ChatColor.GREEN + "Decaimento de folhas definido como " + ChatColor.WHITE + ChatColor.BOLD + mode + ChatColor.RESET + ChatColor.GREEN + ".");
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return MODES.stream()
                    .filter(m -> m.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}