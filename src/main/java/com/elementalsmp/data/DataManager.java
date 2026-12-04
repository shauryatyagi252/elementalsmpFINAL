package com.elementalsmp.data;

import com.elementalsmp.ElementalSMP;
import com.elementalsmp.abilities.AbilityCatalog;
import com.elementalsmp.elements.Element;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DataManager {
    private final ElementalSMP plugin;
    private final File file;
    private final FileConfiguration storage;
    private final Map<UUID, PlayerData> cache = new HashMap<>();

    public DataManager(ElementalSMP plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        this.storage = YamlConfiguration.loadConfiguration(file);
    }

    public PlayerData get(Player player) {
        PlayerData data = cache.computeIfAbsent(player.getUniqueId(), id -> load(id, player.getName()));
        data.setName(player.getName());
        syncFromPdc(player, data);
        return data;
    }

    public PlayerData get(UUID uuid) {
        return cache.computeIfAbsent(uuid, id -> load(id, storage.getString("players." + id + ".name", uuid.toString())));
    }

    private PlayerData load(UUID uuid, String name) {
        String path = "players." + uuid;
        PlayerData data = new PlayerData(uuid);
        data.setName(name);
        data.setElement(Element.byId(storage.getString(path + ".element")));
        data.setTr(Math.max(1, storage.getInt(path + ".tr", 1)));
        data.setXp(Math.max(0, storage.getInt(path + ".xp", 0)));
        data.setCompletedTasks(Math.max(0, storage.getInt(path + ".completed-tasks", 0)));
        data.setElementKills(Math.max(0, storage.getInt(path + ".element-kills", 0)));
        data.getUnlockedAbilities().addAll(storage.getStringList(path + ".unlocked-abilities"));
        ConfigurationSection tasks = storage.getConfigurationSection(path + ".task-progress");
        if (tasks != null) for (String key : tasks.getKeys(false)) data.getTaskProgress().put(key, tasks.getInt(key));
        if (data.getElement() != null && data.getUnlockedAbilities().isEmpty()) refreshUnlocks(data);
        return data;
    }

    private void syncFromPdc(Player player, PlayerData data) {
        String element = player.getPersistentDataContainer().get(plugin.elementKey(), PersistentDataType.STRING);
        Integer tr = player.getPersistentDataContainer().get(plugin.trKey(), PersistentDataType.INTEGER);
        Integer xp = player.getPersistentDataContainer().get(plugin.xpKey(), PersistentDataType.INTEGER);
        if (data.getElement() == null && element != null) data.setElement(Element.byId(element));
        if (tr != null && data.getTr() == 1) data.setTr(Math.max(1, tr));
        if (xp != null && data.getXp() == 0) data.setXp(Math.max(0, xp));
        if (data.getElement() != null) refreshUnlocks(data);
    }

    public void assignElement(Player player, Element element) {
        PlayerData data = get(player);
        data.setElement(element);
        data.setTr(1);
        data.setXp(0);
        data.setCompletedTasks(0);
        data.setElementKills(0);
        data.getTaskProgress().clear();
        data.getUnlockedAbilities().clear();
        refreshUnlocks(data);
        save(player);
    }

    public void clearElement(Player player) {
        PlayerData data = get(player);
        data.setElement(null);
        data.setTr(1);
        data.setXp(0);
        data.getUnlockedAbilities().clear();
        data.getTaskProgress().clear();
        save(player);
    }

    public void refreshUnlocks(PlayerData data) {
        if (data.getElement() == null) return;
        data.getUnlockedAbilities().clear();
        AbilityCatalog.forElement(data.getElement()).stream().filter(a -> a.getTr() <= data.getTr()).forEach(a -> data.getUnlockedAbilities().add(a.getId()));
    }

    public void save(Player player) {
        PlayerData data = get(player);
        write(data);
        if (data.getElement() == null) player.getPersistentDataContainer().remove(plugin.elementKey());
        else player.getPersistentDataContainer().set(plugin.elementKey(), PersistentDataType.STRING, data.getElement().getId());
        player.getPersistentDataContainer().set(plugin.trKey(), PersistentDataType.INTEGER, data.getTr());
        player.getPersistentDataContainer().set(plugin.xpKey(), PersistentDataType.INTEGER, data.getXp());
        flush();
    }

    public void saveAll() {
        for (PlayerData data : cache.values()) write(data);
        flush();
    }

    private void write(PlayerData data) {
        String path = "players." + data.getUuid();
        storage.set(path + ".name", data.getName());
        storage.set(path + ".element", data.getElement() == null ? null : data.getElement().getId());
        storage.set(path + ".tr", data.getTr());
        storage.set(path + ".xp", data.getXp());
        storage.set(path + ".unlocked-abilities", new ArrayList<>(data.getUnlockedAbilities()));
        storage.set(path + ".task-progress", data.getTaskProgress());
        storage.set(path + ".completed-tasks", data.getCompletedTasks());
        storage.set(path + ".element-kills", data.getElementKills());
    }

    private void flush() {
        try { storage.save(file); } catch (IOException exception) { plugin.getLogger().severe("Could not save players.yml: " + exception.getMessage()); }
    }

    public List<PlayerData> allData() {
        List<PlayerData> result = new ArrayList<>();
        ConfigurationSection players = storage.getConfigurationSection("players");
        if (players != null) for (String key : players.getKeys(false)) try { result.add(get(UUID.fromString(key))); } catch (IllegalArgumentException ignored) { }
        for (PlayerData data : cache.values()) if (result.stream().noneMatch(existing -> existing.getUuid().equals(data.getUuid()))) result.add(data);
        return result;
    }
}