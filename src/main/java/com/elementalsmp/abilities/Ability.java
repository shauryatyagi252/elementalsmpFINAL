package com.elementalsmp.abilities;

import com.elementalsmp.elements.Element;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Ability {
    private final String id;
    private final String name;
    private final Element element;
    private final int tr;
    private final String description;
}