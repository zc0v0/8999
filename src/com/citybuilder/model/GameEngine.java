package com.citybuilder.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameEngine {
    private static final int GRID_SIZE = 8;
    private static final int CELL_SIZE = 90;
    private static final int STREET_WIDTH = 25;
    private static final int TOTAL_CELL_SIZE = CELL_SIZE + STREET_WIDTH;
    private static final Random random = new Random();
    
    private Building[][] cityGrid;
    private Resources resources;
    private int turn;
    private List<String> eventLog;
    private List<Person> people;
    private int maxPeople;

    public GameEngine() {
        this.cityGrid = new Building[GRID_SIZE][GRID_SIZE];
        this.resources = new Resources();
        this.turn = 1;
        this.eventLog = new ArrayList<>();
        this.people = new ArrayList<>();
        this.maxPeople = 20;
        initializeGrid();
    }

    private void initializeGrid() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                cityGrid[i][j] = null;
            }
        }
        
        // 添加默认建筑：住宅、商店、发电站各一个
        addInitialBuilding(2, 2, new ResidentialBuilding());
        addInitialBuilding(2, 5, new ShopBuilding());
        addInitialBuilding(5, 3, new PowerStationBuilding());
        
        // 更新资源
        updateResources();
        
        // 添加初始人物
        addNewPeople(15);
    }
    
    private void addInitialBuilding(int row, int col, Building building) {
        if (row >= 0 && row < GRID_SIZE && col >= 0 && col < GRID_SIZE) {
            cityGrid[row][col] = building;
            addEvent("初始建筑：" + building.getName() + " 在位置 (" + (row + 1) + "," + (col + 1) + ")");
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
        
        // 如果是住宅，添加新人物
        if (building instanceof ResidentialBuilding) {
            addNewPeople(building.getPopulation() / 2);
        }
        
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

        int oldPopulation = building.getPopulation();
        building.upgrade();
        int newPopulation = building.getPopulation();
        
        updateResources();
        addEvent("升级了 " + building.getName() + " 到 Lv." + building.getLevel());
        
        // 如果是住宅升级，添加更多人物
        if (building instanceof ResidentialBuilding && newPopulation > oldPopulation) {
            addNewPeople((newPopulation - oldPopulation) / 2);
        }
        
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
        
        // 更新最大人物数量
        maxPeople = Math.max(20, totalPopulation / 2);
    }

    private void addNewPeople(int count) {
        for (int i = 0; i < count && people.size() < maxPeople; i++) {
            int startX = random.nextInt(GRID_SIZE * TOTAL_CELL_SIZE + STREET_WIDTH);
            int startY = random.nextInt(GRID_SIZE * TOTAL_CELL_SIZE + STREET_WIDTH);
            Person person = new Person(startX, startY);
            people.add(person);
        }
    }

    public void updatePeople() {
        List<Building> buildings = getBuildings();
        
        for (Person person : people) {
            person.updateInBuilding();
            
            if (person.isInsideBuilding()) {
                continue;
            }
            
            // 如果人物没有移动，给它一个新目标
            if (!person.isMoving()) {
                if (buildings.size() > 0 && random.nextDouble() < 0.3) {
                    // 选择一个随机建筑作为目标
                    Building target = buildings.get(random.nextInt(buildings.size()));
                    int targetRow = -1, targetCol = -1;
                    
                    // 找到建筑的位置
                    for (int i = 0; i < GRID_SIZE; i++) {
                        for (int j = 0; j < GRID_SIZE; j++) {
                            if (cityGrid[i][j] == target) {
                                targetRow = i;
                                targetCol = j;
                                break;
                            }
                        }
                    }
                    
                    if (targetRow >= 0) {
                        // 设置目标为建筑附近的街道
                        int targetX = targetCol * TOTAL_CELL_SIZE + 
                                      STREET_WIDTH + CELL_SIZE / 2 + 
                                      random.nextInt(30) - 15;
                        int targetY = targetRow * TOTAL_CELL_SIZE + 
                                      STREET_WIDTH + CELL_SIZE / 2 + 
                                      random.nextInt(30) - 15;
                        person.setTarget(targetX, targetY);
                    }
                } else {
                    // 随机在街道上行走
                    int targetX = random.nextInt(GRID_SIZE * TOTAL_CELL_SIZE + STREET_WIDTH);
                    int targetY = random.nextInt(GRID_SIZE * TOTAL_CELL_SIZE + STREET_WIDTH);
                    person.setTarget(targetX, targetY);
                }
            }
            
            // 移动人物
            person.move();
            
            // 检查是否到达建筑附近，可以进入
            if (!person.isMoving() && buildings.size() > 0) {
                for (int i = 0; i < GRID_SIZE; i++) {
                    for (int j = 0; j < GRID_SIZE; j++) {
                        Building building = cityGrid[i][j];
                        if (building != null) {
                            int buildingX = j * TOTAL_CELL_SIZE + 
                                          STREET_WIDTH + CELL_SIZE / 2;
                            int buildingY = i * TOTAL_CELL_SIZE + 
                                          STREET_WIDTH + CELL_SIZE / 2;
                            double distance = Math.sqrt(
                                Math.pow(person.getExactX() - buildingX, 2) + 
                                Math.pow(person.getExactY() - buildingY, 2)
                            );
                            
                            // 如果距离建筑很近，有概率进入
                            if (distance < 60 && random.nextDouble() < 0.25) {
                                // 住宅或商店可以进入
                                if (building instanceof ResidentialBuilding || 
                                    building instanceof ShopBuilding) {
                                    person.enterBuilding(i, j);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private List<Building> getBuildings() {
        List<Building> buildings = new ArrayList<>();
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (cityGrid[i][j] != null) {
                    buildings.add(cityGrid[i][j]);
                }
            }
        }
        return buildings;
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

    public List<Person> getPeople() {
        return people;
    }

    public int getMaxPeople() {
        return maxPeople;
    }
}
