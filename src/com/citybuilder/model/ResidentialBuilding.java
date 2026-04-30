package com.citybuilder.model;

import java.awt.Color;

public class ResidentialBuilding extends Building {
    public static final int MAX_LEVEL = 5;
    public static final int BASE_POPULATION = 10;
    public static final int BASE_POWER = 5;
    public static final int BUILD_COST = 100;

    public static final Color[] LEVEL_COLORS = {
        new Color(173, 216, 230),  // 浅蓝色 - Lv.1
        new Color(144, 238, 144),  // 浅绿色 - Lv.2
        new Color(255, 218, 185),  // 桃色 - Lv.3
        new Color(221, 160, 221),  // 紫色 - Lv.4
        new Color(255, 215, 0)     // 金色 - Lv.5
    };

    public ResidentialBuilding() {
        super("住宅", MAX_LEVEL, LEVEL_COLORS[0], BUILD_COST);
        calculateStats();
    }

    @Override
    public void calculateStats() {
        this.population = BASE_POPULATION * level;
        this.powerConsumption = BASE_POWER * level;
        this.income = 0;
        this.powerProduction = 0;
        this.color = LEVEL_COLORS[level - 1];
    }

    @Override
    public String toString() {
        return "住宅 Lv." + level + " (人口: " + population + ", 耗电: " + powerConsumption + ")";
    }
}
