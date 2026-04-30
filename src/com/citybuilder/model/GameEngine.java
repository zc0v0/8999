package com.citybuilder.model;

import java.util.ArrayList;
import java.util.List;

public class GameEngine {
    private static final int GRID_SIZE = 8;
    private Building[][] cityGrid;
    private Resources resources;
    private int turn;
    private List<String> eventLog;

    public GameEngine() {
        this.cityGrid = new Building[GRID_SIZE][GRID_SIZE];
        this.resources = new Resources();
        this.turn = 1;
        this.eventLog = new ArrayList<>();
        initializeGrid();
    }

    private void initializeGrid() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                cityGrid[i][j] = null;
            }
        }
    }

    public boolean buildBuilding(int row, int col, Building building) {
        if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) {
            addEvent("错误：无效的位置");
            return false;
        }

        if (cityGrid[row][col] != null) {
            addEvent("错误：该位置已有建筑");
            return false;
        }

        if (!resources.spendMoney(building.getBuildCost())) {
            addEvent("错误：资金不足，无法建造");
            return false;
        }

        cityGrid[row][col] = building;
        updateResources();
        addEvent("建造了 " + building.getName() + " 在位置 (" + (row + 1) + "," + (col + 1) + ")");
        return true;
    }

    public boolean upgradeBuilding(int row, int col) {
        if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) {
            addEvent("错误：无效的位置");
            return false;
        }

        Building building = cityGrid[row][col];
        if (building == null) {
            addEvent("错误：该位置没有建筑");
            return false;
        }

        if (!building.canUpgrade()) {
            addEvent("错误：建筑已达到最高等级");
            return false;
        }

        if (!resources.spendMoney(building.getUpgradeCost())) {
            addEvent("错误：资金不足，无法升级");
            return false;
        }

        building.upgrade();
        updateResources();
        addEvent("升级了 " + building.getName() + " 到 Lv." + building.getLevel());
        return true;
    }

    public boolean demolishBuilding(int row, int col) {
        if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) {
            addEvent("错误：无效的位置");
            return false;
        }

        Building building = cityGrid[row][col];
        if (building == null) {
            addEvent("错误：该位置没有建筑");
            return false;
        }

        int refund = (int) (building.getBuildCost() * 0.5);
        resources.addMoney(refund);
        cityGrid[row][col] = null;
        updateResources();
        addEvent("拆除了 " + building.getName() + "，获得退款 " + refund);
        return true;
    }

    public void nextTurn() {
        turn++;
        
        int income = resources.getIncomePerTurn();
        resources.addMoney(income);
        
        if (!resources.hasEnoughPower()) {
            addEvent("警告：电力不足！城市部分功能受到影响");
        }
        
        addEvent("第 " + turn + " 回合结束，收入 " + income);
    }

    private void updateResources() {
        int totalPopulation = 0;
        int totalPowerProduction = 0;
        int totalPowerConsumption = 0;
        int totalIncome = 0;

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                Building building = cityGrid[i][j];
                if (building != null) {
                    totalPopulation += building.getPopulation();
                    totalPowerProduction += building.getPowerProduction();
                    totalPowerConsumption += building.getPowerConsumption();
                    totalIncome += building.getIncome();
                }
            }
        }

        resources.setPopulation(totalPopulation);
        resources.setPowerProduction(totalPowerProduction);
        resources.setPowerConsumption(totalPowerConsumption);
        resources.setIncomePerTurn(totalIncome);
    }

    private void addEvent(String event) {
        eventLog.add(0, "[" + turn + "] " + event);
        if (eventLog.size() > 20) {
            eventLog.remove(eventLog.size() - 1);
        }
    }

    // Getters
    public int getGridSize() {
        return GRID_SIZE;
    }

    public Building getBuilding(int row, int col) {
        if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) {
            return null;
        }
        return cityGrid[row][col];
    }

    public Resources getResources() {
        return resources;
    }

    public int getTurn() {
        return turn;
    }

    public List<String> getEventLog() {
        return new ArrayList<>(eventLog);
    }
}
