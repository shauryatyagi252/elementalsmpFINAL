package com.elementalsmp.gui;

import com.elementalsmp.ElementalSMP;
import com.elementalsmp.abilities.Ability;
import com.elementalsmp.data.PlayerData;
import com.elementalsmp.elements.Element;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

public class ElementGUI {
    public static final String TITLE = "Element Status";
    private final ElementalSMP plugin;

    public ElementGUI(ElementalSMP plugin) { this.plugin = plugin; }

    public void open(Player player) {
        PlayerData data = plugin.getDataManager().get(player);
        Inventory inventory = Bukkit.createInventory(null, 54, Component.text(TITLE));
        Material theme = data.getElement() == null ? Material.GRAY_STAINED_GLASS_PANE : Material.matchMaterial(data.getElement().getIconMaterial());
        if (theme == null) theme = Material.GRAY_STAINED_GLASS_PANE;
        ItemStack filler = item(theme, " ", List.of());
        for (int i = 0; i < inventory.getSize(); i++) inventory.setItem(i, filler);
        inventory.setItem(4, item(theme, "§b" + player.getName(), List.of("§7Element: §f" + plugin.getElementManager().summary(data), "§7TR: §f" + data.getTr(), "§7Element XP: §f" + data.getXp(), "§7Tasks: §f" + data.getCompletedTasks(), "§7Element kills: §f" + data.getElementKills())));
        inventory.setItem(49, item(Material.BOOK, "§eNext TR requirement", List.of("§7" + plugin.getProgressionManager().nextRequirement(data))));
        if (data.getElement() != null) {
            int slot = 19;
            for (Ability ability : com.elementalsmp.abilities.AbilityCatalog.forElement(data.getElement())) {
                if (slot >= 45) break;
                if (ability.getTr() <= data.getTr()) {
                    long cooldown = plugin.getAbilityManager().cooldown(data, ability.getId());
                    List<String> lines = new ArrayList<>(); lines.add("§7TR" + ability.getTr() + " · " + ability.getDescription()); lines.add(cooldown > 0 ? "§cCooldown: " + String.format("%.1fs", cooldown / 1000.0) : "§aReady"); lines.add("§eClick to cast");
                    ItemStack abilityItem = item(theme, "§f" + ability.getName(), lines);
                    ItemMeta meta = abilityItem.getItemMeta(); meta.getPersistentDataContainer().set(plugin.abilityKey(), PersistentDataType.STRING, ability.getId()); abilityItem.setItemMeta(meta);
                    inventory.setItem(slot++, abilityItem);
                }
            }
        }
        player.openInventory(inventory);
    }

    private ItemStack item(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material); ItemMeta meta = item.getItemMeta(); meta.displayName(Component.text(name)); meta.lore(lore.stream().map(Component::text).toList()); item.setItemMeta(meta); return item;
    }
}