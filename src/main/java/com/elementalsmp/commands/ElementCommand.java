package com.elementalsmp.commands;

import com.elementalsmp.ElementalSMP;
import com.elementalsmp.data.PlayerData;
import com.elementalsmp.elements.Element;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class ElementCommand implements CommandExecutor, TabCompleter {
    private final ElementalSMP plugin;
    public ElementCommand(ElementalSMP plugin) { this.plugin = plugin; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) { if (sender instanceof Player player) plugin.getElementGUI().open(player); else sender.sendMessage("Use /element leaderboard from console."); return true; }
        String sub = args[0].toLowerCase();
        if (sub.equals("info")) { showInfo(sender, args.length > 1 ? Bukkit.getPlayerExact(args[1]) : sender instanceof Player p ? p : null); return true; }
        if (sub.equals("abilities")) { if (sender instanceof Player player) plugin.getElementGUI().open(player); return true; }
        if (sub.equals("roll")) { if (args.length == 1 && sender instanceof Player player) plugin.getRollGUI().start(player); else if (sender.hasPermission("elemental.admin") && args.length > 1) { Player target = Bukkit.getPlayerExact(args[1]); if (target != null) { plugin.getDataManager().clearElement(target); plugin.getRollGUI().start(target); } else sender.sendMessage("§cPlayer must be online."); } else sender.sendMessage("§cUsage: /element roll [player]"); return true; }
        if (sub.equals("leaderboard")) { leaderboard(sender); return true; }
        if (sub.equals("cast") && sender instanceof Player player && args.length > 1) { plugin.getAbilityManager().cast(player, String.join("_", Arrays.copyOfRange(args, 1, args.length)).toLowerCase().replace("'", "")); return true; }
        if (!sender.hasPermission("elemental.admin")) { sender.sendMessage("§cYou need elemental.admin."); return true; }
        if (sub.equals("set") && args.length > 2) { Player target = Bukkit.getPlayerExact(args[1]); Element element = Element.byId(args[2]); if (target == null || element == null) sender.sendMessage("§cUsage: /element set <player> <air|water|earth|fire|lightning>"); else { plugin.getDataManager().assignElement(target, element); sender.sendMessage("§aElement assigned."); } return true; }
        if (sub.equals("tr") && args.length > 2) { Player target = Bukkit.getPlayerExact(args[1]); try { if (target == null) throw new NumberFormatException(); plugin.getProgressionManager().setTr(target, Integer.parseInt(args[2])); sender.sendMessage("§aTR updated."); } catch (NumberFormatException e) { sender.sendMessage("§cUsage: /element tr <player> <1-10>"); } return true; }
        if (sub.equals("xp") && args.length > 2) { Player target = Bukkit.getPlayerExact(args[1]); try { if (target == null) throw new NumberFormatException(); plugin.getProgressionManager().addXp(target, Integer.parseInt(args[2])); sender.sendMessage("§aXP updated."); } catch (NumberFormatException e) { sender.sendMessage("§cUsage: /element xp <player> <amount>"); } return true; }
        if (sub.equals("reset") && args.length > 1) { Player target = Bukkit.getPlayerExact(args[1]); if (target != null) { plugin.getDataManager().clearElement(target); sender.sendMessage("§aElement reset."); } return true; }
        if (sub.equals("reload")) { plugin.reloadConfig(); sender.sendMessage("§aElementalSMP configuration reloaded."); return true; }
        sender.sendMessage("§e/element [info|abilities|roll|cast|leaderboard]");
        return true;
    }

    private void showInfo(CommandSender sender, Player player) { if (player == null) { sender.sendMessage("§cPlayer not found or console needs a player name."); return; } PlayerData data = plugin.getDataManager().get(player); sender.sendMessage("§6" + player.getName() + " §7· §f" + plugin.getElementManager().summary(data) + " §7· TR §f" + data.getTr() + " §7· XP §f" + data.getXp() + " §7· Abilities §f" + data.getUnlockedAbilities().size() + " §7· Tasks §f" + data.getCompletedTasks() + " §7· Kills §f" + data.getElementKills()); }
    private void leaderboard(CommandSender sender) { if (!sender.hasPermission("elemental.leaderboard") && !sender.hasPermission("elemental.admin")) { sender.sendMessage("§cYou need elemental.leaderboard."); return; } List<PlayerData> data = new ArrayList<>(plugin.getDataManager().allData()); data.sort(Comparator.comparingInt(PlayerData::getTr).reversed().thenComparingInt(PlayerData::getXp).reversed()); sender.sendMessage("§6§lElement Leaderboard"); int rank = 1; for (PlayerData entry : data) { if (entry.getElement() != null) sender.sendMessage("§e" + rank++ + ". §f" + entry.getName() + " §7- " + entry.getElement().label() + " §7TR§f" + entry.getTr() + " §7XP§f" + entry.getXp() + " §7Abilities§f" + entry.getUnlockedAbilities().size() + " §7Tasks§f" + entry.getCompletedTasks() + " §7Kills§f" + entry.getElementKills()); } }
    @Override public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) { if (args.length == 1) return Arrays.asList("info", "abilities", "roll", "cast", "leaderboard", "set", "tr", "xp", "reset", "reload").stream().filter(s -> s.startsWith(args[0].toLowerCase())).toList(); if (args.length == 3 && args[0].equalsIgnoreCase("set")) return Arrays.stream(new String[]{"air", "water", "earth", "fire", "lightning"}).filter(s -> s.startsWith(args[2].toLowerCase())).toList(); return List.of(); }
}