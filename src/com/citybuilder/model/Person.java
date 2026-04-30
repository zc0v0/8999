package com.citybuilder.model;

import java.awt.Color;
import java.util.Random;

public class Person {
    private static final Random random = new Random();
    
    private int x;
    private int y;
    private int targetX;
    private int targetY;
    private double speed;
    private Color color;
    private boolean isMoving;
    private boolean isInsideBuilding;
    private int buildingRow;
    private int buildingCol;
    private int timeInBuilding;
    private String state; // "walking", "entering", "exiting", "inside"
    
    public Person(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.targetX = startX;
        this.targetY = startY;
        this.speed = 1.0 + random.nextDouble() * 0.5;
        this.color = getRandomPersonColor();
        this.isMoving = false;
        this.isInsideBuilding = false;
        this.state = "walking";
        this.timeInBuilding = 0;
    }
    
    private Color getRandomPersonColor() {
        Color[] colors = {
            new Color(255, 99, 71),   // 西红柿
            new Color(65, 105, 225),   // 皇家蓝
            new Color(34, 139, 34),    // 森林绿
            new Color(255, 165, 0),    // 橙色
            new Color(138, 43, 226),   // 蓝紫色
            new Color(255, 105, 180),  // 热粉色
            new Color(0, 128, 128),    // 水鸭色
            new Color(255, 215, 0)     // 金色
        };
        return colors[random.nextInt(colors.length)];
    }
    
    public void move() {
        if (!isMoving || isInsideBuilding) {
            return;
        }
        
        double dx = targetX - x;
        double dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance < speed) {
            x = targetX;
            y = targetY;
            isMoving = false;
        } else {
            x += (dx / distance) * speed;
            y += (dy / distance) * speed;
        }
    }
    
    public void setTarget(int targetX, int targetY) {
        this.targetX = targetX;
        this.targetY = targetY;
        this.isMoving = true;
        this.state = "walking";
    }
    
    public void enterBuilding(int row, int col) {
        this.isInsideBuilding = true;
        this.buildingRow = row;
        this.buildingCol = col;
        this.state = "entering";
        this.timeInBuilding = 50 + random.nextInt(100);
    }
    
    public void exitBuilding() {
        this.isInsideBuilding = false;
        this.state = "exiting";
    }
    
    public void updateInBuilding() {
        if (isInsideBuilding) {
            timeInBuilding--;
            if (timeInBuilding <= 0) {
                exitBuilding();
            }
        }
    }
    
    // Getters and Setters
    public int getX() {
        return (int) x;
    }
    
    public int getY() {
        return (int) y;
    }
    
    public double getExactX() {
        return x;
    }
    
    public double getExactY() {
        return y;
    }
    
    public void setX(int x) {
        this.x = x;
    }
    
    public void setY(int y) {
        this.y = y;
    }
    
    public Color getColor() {
        return color;
    }
    
    public boolean isMoving() {
        return isMoving;
    }
    
    public boolean isInsideBuilding() {
        return isInsideBuilding;
    }
    
    public String getState() {
        return state;
    }
    
    public int getBuildingRow() {
        return buildingRow;
    }
    
    public int getBuildingCol() {
        return buildingCol;
    }
}
