package com.citybuilder.model;

import java.awt.Color;

public class ShopBuilding extends Building {
    public static final int MAX_LEVEL = 5;
    public static final int BASE_INCOME = 15;
    public static final int BASE_POWER = 10;
    public static final int BUILD_COST = 200;

    public static final Color[] LEVEL_COLORS = {
        new Color(255, 192, 203),  // 浅粉色 - Lv.1
        new Color(255, 160, 122),  // 浅鲑鱼色 - Lv.2
        new Color(255, 127, 80),   // 珊瑚色 - Lv.3
        new Color(255, 99, 71),    // 西红柿色 - Lv.4
        new Color(255, 69, 0)      // 红橙色 - Lv.5
    };

    public ShopBuilding() {
        super("商店", MAX_LEVEL, LEVEL_COLORS[0], BUILD_COST);
        calculateStats();
    }

    @Override
    public void calculateStats() {
        this.income = BASE_INCOME * level;
        this.powerConsumption = BASE_POWER * level;
        this.population = 0;
        this.powerProduction = 0;
        this.color = LEVEL_COLORS[level - 1];
    }

    @Override
    public String toString() {
        return "商店 Lv." + level + " (收入: " + income + ", 耗电: " + powerConsumption + ")";
    }
}
