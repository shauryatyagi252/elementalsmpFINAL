package com.elementalsmp.tr;

import com.elementalsmp.ElementalSMP;
import com.elementalsmp.abilities.AbilityCatalog;
import com.elementalsmp.data.DataManager;
import com.elementalsmp.data.PlayerData;
import com.elementalsmp.elements.Element;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ProgressionManager {
    private final ElementalSMP plugin;
    private final DataManager dataManager;

    public ProgressionManager(ElementalSMP plugin, DataManager dataManager) { this.plugin = plugin; this.dataManager = dataManager; }

    public void awardActivity(Player player, String task, int amount, int xp) {
        PlayerData data = dataManager.get(player);
        if (data.getElement() == null) return;
        data.getTaskProgress().merge(task, amount, Integer::sum);
        data.setCompletedTasks(data.getCompletedTasks() + amount);
        data.setXp(data.getXp() + xp);
        tryAdvance(player, data);
    }

    public void abilityUsed(Player player) {
        PlayerData data = dataManager.get(player);
        if (data.getElement() == null) return;
        String task = plugin.getConfig().getString("progression." + data.getElement().getId() + ".tr." + Math.min(10, data.getTr() + 1) + ".task", data.getElement().getId() + "_casts");
        awardActivity(player, task, 1, 3);
    }

    public void addXp(Player player, int amount) { PlayerData data = dataManager.get(player); data.setXp(Math.max(0, data.getXp() + amount)); tryAdvance(player, data); }

    public void setTr(Player player, int tr) {
        PlayerData data = dataManager.get(player);
        data.setTr(Math.max(1, Math.min(10, tr)));
        dataManager.refreshUnlocks(data);
        dataManager.save(player);
    }

    public void tryAdvance(Player player, PlayerData data) {
        if (data.getElement() == null) return;
        while (data.getTr() < 10) {
            int next = data.getTr() + 1;
            String path = "progression." + data.getElement().getId() + ".tr." + next;
            int requiredXp = plugin.getConfig().getInt(path + ".xp", next * 100);
            String task = plugin.getConfig().getString(path + ".task", "progression");
            int taskAmount = plugin.getConfig().getInt(path + ".task-amount", next);
            Material material = Material.matchMaterial(plugin.getConfig().getString(path + ".material", "STONE"));
            int materialAmount = plugin.getConfig().getInt(path + ".material-amount", 1);
            if (data.getXp() < requiredXp || data.getTaskProgress().getOrDefault(task, 0) < taskAmount || material == null || !player.getInventory().contains(material, materialAmount)) break;
            player.getInventory().removeItem(new org.bukkit.inventory.ItemStack(material, materialAmount));
            data.setTr(next);
            dataManager.refreshUnlocks(data);
            player.sendMessage(plugin.message("progressed").replace("{tr}", String.valueOf(next)));
        }
        dataManager.save(player);
    }

    public String nextRequirement(PlayerData data) {
        if (data.getElement() == null || data.getTr() >= 10) return "MAX TR reached";
        int next = data.getTr() + 1;
        String path = "progression." + data.getElement().getId() + ".tr." + next;
        return "TR" + next + " · " + plugin.getConfig().getInt(path + ".xp", next * 100) + " XP · " + plugin.getConfig().getInt(path + ".task-amount", next) + " " + plugin.getConfig().getString(path + ".task", "task") + " · " + plugin.getConfig().getInt(path + ".material-amount", 1) + "x " + plugin.getConfig().getString(path + ".material", "STONE");
    }
}