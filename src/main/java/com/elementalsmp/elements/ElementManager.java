package com.elementalsmp.elements;

import com.elementalsmp.ElementalSMP;
import com.elementalsmp.data.DataManager;
import com.elementalsmp.data.PlayerData;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public class ElementManager {
    private final ElementalSMP plugin;
    private final DataManager dataManager;

    public ElementManager(ElementalSMP plugin, DataManager dataManager) { this.plugin = plugin; this.dataManager = dataManager; }

    public Element roll() {
        double total = 0;
        for (Element element : Element.values()) total += chance(element);
        double value = ThreadLocalRandom.current().nextDouble(total);
        for (Element element : Element.values()) { value -= chance(element); if (value < 0) return element; }
        return Element.LIGHTNING;
    }

    private double chance(Element element) { return plugin.getConfig().getDouble("roll-chances." + element.getId(), switch (element) { case AIR -> 39.68; case WATER -> 31.75; case EARTH -> 19.84; case FIRE -> 7.94; case LIGHTNING -> 0.79; }); }

    public void assignRolled(Player player) {
        Element element = roll();
        dataManager.assignElement(player, element);
        player.sendMessage("§6§l🎲 ELEMENT ROLL");
        player.sendMessage("§fYou rolled: §e" + element.label());
    }

    public String summary(PlayerData data) { return data.getElement() == null ? "None" : data.getElement().label(); }
}