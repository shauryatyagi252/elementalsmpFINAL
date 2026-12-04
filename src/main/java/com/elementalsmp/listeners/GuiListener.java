package com.elementalsmp.listeners;

import com.elementalsmp.ElementalSMP;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class GuiListener implements Listener {
    private final ElementalSMP plugin;
    public GuiListener(ElementalSMP plugin) { this.plugin = plugin; }

    @EventHandler public void onClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals(com.elementalsmp.gui.RollGUI.TITLE) || event.getView().getTitle().equals(com.elementalsmp.gui.ElementGUI.TITLE)) {
            event.setCancelled(true);
            if (event.getView().getTitle().equals(com.elementalsmp.gui.ElementGUI.TITLE) && event.getCurrentItem() != null) {
                ItemMeta meta = event.getCurrentItem().getItemMeta();
                if (meta != null) { String id = meta.getPersistentDataContainer().get(plugin.abilityKey(), PersistentDataType.STRING); if (id != null) plugin.getAbilityManager().cast((org.bukkit.entity.Player) event.getWhoClicked(), id); }
            }
        }
    }

    @EventHandler public void onClose(InventoryCloseEvent event) { if (event.getView().getTitle().equals(com.elementalsmp.gui.RollGUI.TITLE)) plugin.getRollGUI().remove((org.bukkit.entity.Player) event.getPlayer()); }
}