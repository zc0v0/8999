package com.citybuilder.model;

public class Resources {
    private int money;
    private int population;
    private int powerProduction;
    private int powerConsumption;
    private int incomePerTurn;

    public Resources() {
        this.money = 5000;
        this.population = 0;
        this.powerProduction = 0;
        this.powerConsumption = 0;
        this.incomePerTurn = 0;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public void addMoney(int amount) {
        this.money += amount;
    }

    public boolean spendMoney(int amount) {
        if (this.money >= amount) {
            this.money -= amount;
            return true;
        }
        return false;
    }

    public int getPopulation() {
        return population;
    }

    public void setPopulation(int population) {
        this.population = population;
    }

    public int getPowerProduction() {
        return powerProduction;
    }

    public void setPowerProduction(int powerProduction) {
        this.powerProduction = powerProduction;
    }

    public int getPowerConsumption() {
        return powerConsumption;
    }

    public void setPowerConsumption(int powerConsumption) {
        this.powerConsumption = powerConsumption;
    }

    public int getNetPower() {
        return powerProduction - powerConsumption;
    }

    public int getIncomePerTurn() {
        return incomePerTurn;
    }

    public void setIncomePerTurn(int incomePerTurn) {
        this.incomePerTurn = incomePerTurn;
    }

    public boolean hasEnoughPower() {
        if (powerProduction == 0 && powerConsumption == 0) {
            return true;
        }
        return getNetPower() >= 0;
    }

    public boolean canBuildWithPower(Building building) {
        if (building instanceof PowerStationBuilding) {
            return true;
        }
        if (powerProduction == 0 && powerConsumption == 0) {
            return true;
        }
        int newPowerConsumption = powerConsumption + building.getPowerConsumption();
        return powerProduction >= newPowerConsumption;
    }

    @Override
    public String toString() {
        return "Resources{" +
                "money=" + money +
                ", population=" + population +
                ", powerProduction=" + powerProduction +
                ", powerConsumption=" + powerConsumption +
                ", incomePerTurn=" + incomePerTurn +
                '}';
    }
}
