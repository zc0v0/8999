package com.citybuilder.model;

import java.awt.Color;

public class PowerStationBuilding extends Building {
    public static final int MAX_LEVEL = 5;
    public static final int BASE_POWER_PRODUCTION = 50;
    public static final int BUILD_COST = 500;

    public static final Color[] LEVEL_COLORS = {
        new Color(192, 192, 192),  // 银色 - Lv.1
        new Color(169, 169, 169),  // 深灰色 - Lv.2
        new Color(139, 69, 19),    // 马鞍棕色 - Lv.3
        new Color(105, 105, 105),  // 暗灰色 - Lv.4
        new Color(47, 79, 79)      // 深石板灰 - Lv.5
    };

    public PowerStationBuilding() {
        super("发电站", MAX_LEVEL, LEVEL_COLORS[0], BUILD_COST);
        calculateStats();
    }

    @Override
    public void calculateStats() {
        this.powerProduction = BASE_POWER_PRODUCTION * level;
        this.powerConsumption = 0;
        this.population = 0;
        this.income = 0;
        this.color = LEVEL_COLORS[level - 1];
    }

    @Override
    public String toString() {
        return "发电站 Lv." + level + " (发电: " + powerProduction + ")";
    }
}
