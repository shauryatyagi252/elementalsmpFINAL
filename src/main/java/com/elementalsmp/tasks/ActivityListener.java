package com.elementalsmp.tasks;

import com.elementalsmp.ElementalSMP;
import com.elementalsmp.data.DataManager;
import com.elementalsmp.data.PlayerData;
import com.elementalsmp.elements.Element;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ActivityListener implements Listener {
    private final ElementalSMP plugin;
    private final DataManager dataManager;
    private final Map<UUID, Long> movementGate = new HashMap<>();

    public ActivityListener(ElementalSMP plugin, DataManager dataManager) { this.plugin = plugin; this.dataManager = dataManager; }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        Player player = event.getEntity().getKiller();
        if (player == null) return;
        PlayerData data = dataManager.get(player);
        if (data.getElement() == null) return;
        data.setElementKills(data.getElementKills() + 1);
        String task = switch (data.getElement()) {
            case FIRE -> event.getEntityType() == EntityType.BLAZE || event.getEntityType() == EntityType.MAGMA_CUBE ? "blaze_hunts" : "fire_casts";
            case WATER -> event.getEntityType() == EntityType.DROWNED || event.getEntityType() == EntityType.GUARDIAN || event.getEntityType() == EntityType.GLOW_SQUID ? "aquatic_hunts" : "water_casts";
            case AIR -> event.getEntityType() == EntityType.PHANTOM || event.getEntityType() == EntityType.BREEZE ? "phantom_hunts" : "air_casts";
            case EARTH -> event.getEntityType() == EntityType.IRON_GOLEM || event.getEntityType() == EntityType.RAVAGER ? "mountain_legend" : "earth_casts";
            case LIGHTNING -> event.getEntityType() == EntityType.CREEPER ? "charged_hunts" : "thunder_events";
        };
        plugin.getProgressionManager().awardActivity(player, task, 1, 8);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        PlayerData data = dataManager.get(event.getPlayer());
        if (data.getElement() != Element.EARTH) return;
        Material type = event.getBlock().getType();
        String task = type.name().contains("ORE") || type == Material.DEEPSLATE ? "stone_mining" : "earth_casts";
        plugin.getProgressionManager().awardActivity(event.getPlayer(), task, 1, 2);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null || event.getFrom().getWorld() != event.getTo().getWorld()) return;
        if (event.getFrom().distanceSquared(event.getTo()) < 1) return;
        PlayerData data = dataManager.get(event.getPlayer());
        if (data.getElement() != Element.AIR) return;
        long now = System.currentTimeMillis();
        if (movementGate.getOrDefault(event.getPlayer().getUniqueId(), 0L) > now) return;
        movementGate.put(event.getPlayer().getUniqueId(), now + 1000);
        plugin.getProgressionManager().awardActivity(event.getPlayer(), "air_travel", 1, 2);
    }
}