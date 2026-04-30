package com.citybuilder.model;

import java.awt.Color;

public abstract class Building {
    protected String name;
    protected int level;
    protected int maxLevel;
    protected int population;
    protected int income;
    protected int powerConsumption;
    protected int powerProduction;
    protected Color color;
    protected int buildCost;
    protected int upgradeCost;

    public Building(String name, int maxLevel, Color color, int buildCost) {
        this.name = name;
        this.level = 1;
        this.maxLevel = maxLevel;
        this.color = color;
        this.buildCost = buildCost;
        this.upgradeCost = buildCost;
    }

    public abstract void calculateStats();

    public boolean canUpgrade() {
        return level < maxLevel;
    }

    public void upgrade() {
        if (canUpgrade()) {
            level++;
            calculateStats();
            upgradeCost = (int) (upgradeCost * 1.5);
        }
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public int getPopulation() {
        return population;
    }

    public int getIncome() {
        return income;
    }

    public int getPowerConsumption() {
        return powerConsumption;
    }

    public int getPowerProduction() {
        return powerProduction;
    }

    public Color getColor() {
        return color;
    }

    public int getBuildCost() {
        return buildCost;
    }

    public int getUpgradeCost() {
        return upgradeCost;
    }

    @Override
    public String toString() {
        return name + " Lv." + level;
    }
}
