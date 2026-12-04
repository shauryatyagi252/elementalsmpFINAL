package com.elementalsmp.listeners;

import com.elementalsmp.ElementalSMP;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {
    private final ElementalSMP plugin;
    public PlayerListener(ElementalSMP plugin) { this.plugin = plugin; }

    @EventHandler public void onJoin(PlayerJoinEvent event) { plugin.getDataManager().get(event.getPlayer()); if (plugin.getDataManager().get(event.getPlayer()).getElement() == null) Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.getRollGUI().start(event.getPlayer()), 20); }
    @EventHandler public void onQuit(PlayerQuitEvent event) { plugin.getDataManager().save(event.getPlayer()); plugin.getRollGUI().remove(event.getPlayer()); }
}