package com.thrones.pineappleEssentials;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class KitCommand implements CommandExecutor, TabCompleter {
    private static final String KIT_TAG = "starter_kit_used";
    private static final String RESET_PERMISSION = "pineapple.kit.reset";

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        // /kit reset <jogador>
        if (args.length >= 1 && args[0].equalsIgnoreCase("reset")) {
            return handleReset(sender, args);
        }

        // /kit normal
        if (!(sender instanceof Player p)) return true;

        Inventory inv = p.getInventory();
        if (!p.getScoreboardTags().contains(KIT_TAG)) {
            if (inv.isEmpty()) {
                inv.addItem(new ItemStack(Material.STONE_SWORD));
                inv.addItem(new ItemStack(Material.STONE_PICKAXE));
                inv.addItem(new ItemStack(Material.STONE_AXE));
                p.sendMessage(ChatColor.GREEN + "Parabéns, você resgatou seu " + ChatColor.WHITE + ChatColor.BOLD + "Kit Inicial" + ChatColor.RESET + ChatColor.GREEN + "!");
                p.addScoreboardTag(KIT_TAG);
                p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
            } else {
                p.sendMessage(ChatColor.RED + "Por favor, esvazie seu inventário primeiro.");
            }
        } else {
            p.sendMessage(ChatColor.RED + "Você já resgatou seu " + ChatColor.WHITE + ChatColor.BOLD + "Kit Inicial" + ChatColor.RESET + ChatColor.RED + ".");
        }
        return true;
    }

    private boolean handleReset(CommandSender sender, String[] args) {
        if (!sender.hasPermission(RESET_PERMISSION)) {
            sender.sendMessage(ChatColor.RED + "Você não tem permissão para isso.");
            return true;
        }
        if (args.length > 2) {
            sender.sendMessage(ChatColor.RED + "Uso: /kit reset [jogador]");
            return true;
        }

        List<Player> targets = new ArrayList<>();

        if (args.length == 1) {
            // /kit reset -> reseta o próprio kit
            if (!(sender instanceof Player self)) {
                sender.sendMessage(ChatColor.RED + "O console precisa informar um jogador: /kit reset <jogador>");
                return true;
            }
            targets.add(self);
        } else {
            String input = args[1];
            if (input.startsWith("@")) {
                try {
                    for (Entity entity : Bukkit.selectEntities(sender, input)) {
                        if (entity instanceof Player player) targets.add(player);
                    }
                } catch (IllegalArgumentException ex) {
                    sender.sendMessage(ChatColor.RED + "Seletor inválido: " + input);
                    return true;
                }
            } else {
                Player player = Bukkit.getPlayerExact(input);
                if (player != null) targets.add(player);
            }
        }

        if (targets.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "Nenhum jogador encontrado (ele precisa estar online).");
            return true;
        }

        int reset = 0;
        for (Player target : targets) {
            if (!target.getScoreboardTags().contains(KIT_TAG)) continue;
            target.removeScoreboardTag(KIT_TAG);
            reset++;
            target.sendMessage(ChatColor.GREEN + "Seu " + ChatColor.WHITE + ChatColor.BOLD + "Kit Inicial" + ChatColor.RESET
                    + ChatColor.GREEN + " foi resetado! Use /kit para resgatá-lo de novo.");
        }

        // Quem rodou o comando só recebe resumo se não for o único alvo
        boolean onlySelf = targets.size() == 1 && targets.get(0).equals(sender);
        if (!onlySelf) {
            if (reset == 0) {
                sender.sendMessage(ChatColor.YELLOW + "Nenhum dos jogadores selecionados tinha resgatado o Kit Inicial.");
            } else {
                sender.sendMessage(ChatColor.GREEN + "Kit Inicial resetado para " + ChatColor.WHITE + ChatColor.BOLD + reset
                        + ChatColor.RESET + ChatColor.GREEN + (reset == 1 ? " jogador." : " jogadores."));
            }
        } else if (reset == 0) {
            sender.sendMessage(ChatColor.YELLOW + "Você ainda não resgatou o Kit Inicial.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission(RESET_PERMISSION)) return List.of();

        if (args.length == 1) {
            return "reset".startsWith(args[0].toLowerCase()) ? List.of("reset") : List.of();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("reset")) {
            List<String> options = new ArrayList<>(List.of("@s", "@p", "@a", "@r"));
            Bukkit.getOnlinePlayers().forEach(p -> options.add(p.getName()));
            return options.stream()
                    .filter(o -> o.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}