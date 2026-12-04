package com.elementalsmp.elements;

import lombok.Getter;

@Getter
public enum Element {
    AIR("air", "🌪️", "AIR", "FEATHER"),
    WATER("water", "💧", "WATER", "WATER_BUCKET"),
    EARTH("earth", "🪨", "EARTH", "COBBLESTONE"),
    FIRE("fire", "🔥", "FIRE", "FIRE_CHARGE"),
    LIGHTNING("lightning", "⚡", "LIGHTNING", "LIGHTNING_ROD");

    private final String id;
    private final String symbol;
    private final String displayName;
    private final String iconMaterial;

    Element(String id, String symbol, String displayName, String iconMaterial) {
        this.id = id;
        this.symbol = symbol;
        this.displayName = displayName;
        this.iconMaterial = iconMaterial;
    }

    public static Element byId(String value) {
        if (value == null) return null;
        for (Element element : values()) if (element.id.equalsIgnoreCase(value) || element.name().equalsIgnoreCase(value)) return element;
        return null;
    }

    public String label() {
        return symbol + " " + displayName;
    }
}