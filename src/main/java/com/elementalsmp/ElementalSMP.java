package com.elementalsmp;

import com.elementalsmp.abilities.AbilityManager;
import com.elementalsmp.commands.ElementCommand;
import com.elementalsmp.data.DataManager;
import com.elementalsmp.elements.ElementManager;
import com.elementalsmp.gui.ElementGUI;
import com.elementalsmp.gui.RollGUI;
import com.elementalsmp.listeners.GuiListener;
import com.elementalsmp.listeners.PlayerListener;
import com.elementalsmp.tasks.ActivityListener;
import com.elementalsmp.tr.ProgressionManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public class ElementalSMP extends JavaPlugin {
    private DataManager dataManager;
    private ElementManager elementManager;
    private ProgressionManager progressionManager;
    private AbilityManager abilityManager;
    private ElementGUI elementGUI;
    private RollGUI rollGUI;
    private NamespacedKey elementKey;
    private NamespacedKey trKey;
    private NamespacedKey xpKey;
    private NamespacedKey abilityKey;

    @Override public void onEnable() {
        saveDefaultConfig();
        elementKey = new NamespacedKey(this, "element"); trKey = new NamespacedKey(this, "tr"); xpKey = new NamespacedKey(this, "xp"); abilityKey = new NamespacedKey(this, "ability");
        dataManager = new DataManager(this); elementManager = new ElementManager(this, dataManager); progressionManager = new ProgressionManager(this, dataManager); abilityManager = new AbilityManager(this, dataManager); elementGUI = new ElementGUI(this); rollGUI = new RollGUI(this);
        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this); Bukkit.getPluginManager().registerEvents(new ActivityListener(this, dataManager), this); Bukkit.getPluginManager().registerEvents(new GuiListener(this), this);
        ElementCommand command = new ElementCommand(this); getCommand("element").setExecutor(command); getCommand("element").setTabCompleter(command);
        getLogger().info("ElementalSMP enabled with 5 elements and 50 abilities.");
    }

    @Override public void onDisable() { if (dataManager != null) dataManager.saveAll(); }
    public String message(String key) { return ChatColor.translateAlternateColorCodes('&', getConfig().getString("messages." + key, "")); }
    public DataManager getDataManager() { return dataManager; }
    public ElementManager getElementManager() { return elementManager; }
    public ProgressionManager getProgressionManager() { return progressionManager; }
    public AbilityManager getAbilityManager() { return abilityManager; }
    public ElementGUI getElementGUI() { return elementGUI; }
    public RollGUI getRollGUI() { return rollGUI; }
    public NamespacedKey elementKey() { return elementKey; }
    public NamespacedKey trKey() { return trKey; }
    public NamespacedKey xpKey() { return xpKey; }
    public NamespacedKey abilityKey() { return abilityKey; }
}