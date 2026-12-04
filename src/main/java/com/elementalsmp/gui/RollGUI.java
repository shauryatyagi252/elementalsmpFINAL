package com.elementalsmp.gui;

import com.elementalsmp.ElementalSMP;
import com.elementalsmp.elements.Element;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import net.kyori.adventure.text.Component;

import java.util.HashMap;
import java.util.Map;

public class RollGUI {
    public static final String TITLE = "🎲 ELEMENT ROLL";
    private final ElementalSMP plugin;
    private final Map<Player, Inventory> sessions = new HashMap<>();

    public RollGUI(ElementalSMP plugin) { this.plugin = plugin; }

    public void start(Player player) {
        if (plugin.getDataManager().get(player).getElement() != null) { player.sendMessage("§cYou already have a permanent element. An admin must reset it first."); return; }
        Inventory inventory = Bukkit.createInventory(null, 27, Component.text(TITLE));
        sessions.put(player, inventory);
        player.openInventory(inventory);
        new BukkitRunnable() {
            int tick;
            int index;
            @Override public void run() {
                if (!player.isOnline() || sessions.get(player) != inventory) { cancel(); return; }
                index = (index + 1) % Element.values().length;
                render(inventory, index);
                if (++tick >= 35) { finish(player, inventory); cancel(); }
            }
        }.runTaskTimer(plugin, 0, 3);
    }

    private void render(Inventory inventory, int selected) {
        for (int i = 0; i < Element.values().length; i++) {
            Element element = Element.values()[i];
            ItemStack item = new ItemStack(Material.matchMaterial(element.getIconMaterial()) == null ? Material.STONE : Material.matchMaterial(element.getIconMaterial()));
            ItemMeta meta = item.getItemMeta(); meta.displayName(Component.text((i == selected ? "§a§l▶ " : "§7") + element.label())); meta.lore(java.util.List.of(Component.text("§7Chance: §f" + chance(element) + "%"))); item.setItemMeta(meta); inventory.setItem(10 + i, item);
        }
    }

    private String chance(Element element) { return String.format("%.2f", plugin.getConfig().getDouble("roll-chances." + element.getId())); }

    private void finish(Player player, Inventory inventory) {
        if (!player.isOnline()) return;
        plugin.getElementManager().assignRolled(player);
        Element result = plugin.getDataManager().get(player).getElement();
        render(inventory, result.ordinal());
        player.sendMessage("§aYour element is permanent and has been saved.");
        Bukkit.getScheduler().runTaskLater(plugin, () -> { sessions.remove(player); if (player.getOpenInventory().getTopInventory().equals(inventory)) player.closeInventory(); }, 50);
    }

    public boolean owns(Inventory inventory) { return sessions.containsValue(inventory); }
    public void remove(Player player) { sessions.remove(player); }
}