package com.elementalsmp.data;

import com.elementalsmp.elements.Element;
import lombok.Data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Data
public class PlayerData {
    private final UUID uuid;
    private String name;
    private Element element;
    private int tr = 1;
    private int xp;
    private final Set<String> unlockedAbilities = new HashSet<>();
    private final Map<String, Integer> taskProgress = new HashMap<>();
    private final Map<String, Long> cooldowns = new HashMap<>();
    private int completedTasks;
    private int elementKills;
}