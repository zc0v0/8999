package com.citybuilder.gui;

import com.citybuilder.model.Building;
import com.citybuilder.model.GameEngine;
import com.citybuilder.model.Person;
import com.citybuilder.model.ResidentialBuilding;
import com.citybuilder.model.ShopBuilding;
import com.citybuilder.model.PowerStationBuilding;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CityMapPanel extends JPanel {
    public static final int CELL_SIZE = 90;
    public static final int STREET_WIDTH = 25;
    public static final int TOTAL_CELL_SIZE = CELL_SIZE + STREET_WIDTH;
    private static final int GRID_SIZE = 8;
    
    private GameEngine gameEngine;
    private int selectedRow;
    private int selectedCol;
    private CityBuilderGUI parentGUI;

    public CityMapPanel(GameEngine gameEngine, CityBuilderGUI parentGUI) {
        this.gameEngine = gameEngine;
        this.parentGUI = parentGUI;
        this.selectedRow = -1;
        this.selectedCol = -1;
        
        setPreferredSize(new Dimension(
            GRID_SIZE * TOTAL_CELL_SIZE + STREET_WIDTH,
            GRID_SIZE * TOTAL_CELL_SIZE + STREET_WIDTH
        ));
        setBackground(new Color(80, 80, 80));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    private void handleMouseClick(int x, int y) {
        int col = (x - STREET_WIDTH) / TOTAL_CELL_SIZE;
        int row = (y - STREET_WIDTH) / TOTAL_CELL_SIZE;
        
        int cellX = (x - STREET_WIDTH) % TOTAL_CELL_SIZE;
        int cellY = (y - STREET_WIDTH) % TOTAL_CELL_SIZE;
        
        if (row >= 0 && row < GRID_SIZE && col >= 0 && col < GRID_SIZE &&
            cellX >= 0 && cellX < CELL_SIZE && cellY >= 0 && cellY < CELL_SIZE) {
            selectedRow = row;
            selectedCol = col;
            parentGUI.handleCellClick(row, col);
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        drawStreets(g2d);
        drawBuildings(g2d);
        drawPeople(g2d);
    }

    private void drawStreets(Graphics2D g2d) {
        // 街道背景（深灰色）
        g2d.setColor(new Color(70, 70, 70));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // 绘制横向街道
        for (int row = 0; row <= GRID_SIZE; row++) {
            int y = row * TOTAL_CELL_SIZE;
            g2d.setColor(new Color(60, 60, 60));
            g2d.fillRect(0, y, getWidth(), STREET_WIDTH);
            
            // 街道中心线（黄色虚线）
            g2d.setColor(new Color(255, 255, 0, 200));
            for (int x = 0; x < getWidth(); x += 30) {
                g2d.fillRect(x, y + STREET_WIDTH / 2 - 3, 15, 6);
            }
        }
        
        // 绘制纵向街道
        for (int col = 0; col <= GRID_SIZE; col++) {
            int x = col * TOTAL_CELL_SIZE;
            g2d.setColor(new Color(60, 60, 60));
            g2d.fillRect(x, 0, STREET_WIDTH, getHeight());
            
            // 街道中心线（黄色虚线）
            g2d.setColor(new Color(255, 255, 0, 200));
            for (int y = 0; y < getHeight(); y += 30) {
                g2d.fillRect(x + STREET_WIDTH / 2 - 3, y, 6, 15);
            }
        }
        
        // 绘制人行道（棕褐色）
        g2d.setColor(new Color(210, 180, 140));
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int x = col * TOTAL_CELL_SIZE;
                int y = row * TOTAL_CELL_SIZE;
                
                // 四条人行道
                g2d.fillRect(x, y, TOTAL_CELL_SIZE, 4);
                g2d.fillRect(x, y, 4, TOTAL_CELL_SIZE);
                g2d.fillRect(x, y + TOTAL_CELL_SIZE - 4, TOTAL_CELL_SIZE, 4);
                g2d.fillRect(x + TOTAL_CELL_SIZE - 4, y, 4, TOTAL_CELL_SIZE);
                
                // 人行道纹理
                g2d.setColor(new Color(180, 150, 110, 100));
                for (int i = 0; i < 3; i++) {
                    int dotX = x + 5 + i * 20;
                    int dotY = y + 5 + i * 15;
                    g2d.fillOval(dotX, dotY, 2, 2);
                }
                g2d.setColor(new Color(210, 180, 140));
            }
        }
    }

    private void drawBuildings(Graphics2D g2d) {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int x = col * TOTAL_CELL_SIZE + STREET_WIDTH;
                int y = row * TOTAL_CELL_SIZE + STREET_WIDTH;
                
                Building building = gameEngine.getBuilding(row, col);
                
                if (building == null) {
                    // 空地 - 草地
                    g2d.setColor(new Color(120, 200, 120, 150));
                    g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    g2d.setColor(new Color(34, 139, 34));
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawRect(x, y, CELL_SIZE, CELL_SIZE);
                    g2d.setStroke(new BasicStroke(1));
                    
                    // 草地纹理
                    g2d.setColor(new Color(50, 150, 50, 80));
                    for (int i = 0; i < 8; i++) {
                        int grassX = x + 8 + (int)(Math.random() * (CELL_SIZE - 16));
                        int grassY = y + 8 + (int)(Math.random() * (CELL_SIZE - 16));
                        g2d.fillOval(grassX, grassY, 4, 4);
                    }
                } else {
                    drawBuilding(g2d, building, x, y, row, col);
                }
                
                // 选中边框
                if (row == selectedRow && col == selectedCol) {
                    g2d.setColor(Color.RED);
                    g2d.setStroke(new BasicStroke(4));
                    g2d.drawRect(x - 2, y - 2, CELL_SIZE + 4, CELL_SIZE + 4);
                    g2d.setStroke(new BasicStroke(1));
                }
            }
        }
    }

    private void drawBuilding(Graphics2D g2d, Building building, int x, int y, int row, int col) {
        // 建筑阴影
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillRect(x + 5, y + 5, CELL_SIZE, CELL_SIZE);
        
        // 建筑主体
        g2d.setColor(building.getColor());
        g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
        
        // 建筑边框
        g2d.setColor(building.getColor().darker());
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x, y, CELL_SIZE, CELL_SIZE);
        g2d.setStroke(new BasicStroke(1));
        
        // 建筑类型特定的绘制
        if (building instanceof ResidentialBuilding) {
            drawResidentialBuilding(g2d, building, x, y);
        } else if (building instanceof ShopBuilding) {
            drawShopBuilding(g2d, building, x, y);
        } else if (building instanceof PowerStationBuilding) {
            drawPowerStationBuilding(g2d, building, x, y);
        }
        
        // 绘制等级
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 12));
        FontMetrics fm = g2d.getFontMetrics();
        String levelText = "Lv." + building.getLevel();
        int textWidth = fm.stringWidth(levelText);
        g2d.drawString(levelText, x + CELL_SIZE - textWidth - 5, y + CELL_SIZE - 5);
        
        // 绘制星星表示等级
        drawStars(g2d, building.getLevel(), x + 8, y + 8);
    }

    private void drawResidentialBuilding(Graphics2D g2d, Building building, int x, int y) {
        // 屋顶
        g2d.setColor(new Color(139, 69, 19));
        int[] roofX = {x + 8, x + CELL_SIZE / 2, x + CELL_SIZE - 8};
        int[] roofY = {y + 20, y + 8, y + 20};
        g2d.fillPolygon(roofX, roofY, 3);
        
        // 屋顶边框
        g2d.setColor(new Color(101, 67, 33));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawPolygon(roofX, roofY, 3);
        g2d.setStroke(new BasicStroke(1));
        
        // 窗户
        g2d.setColor(new Color(135, 206, 250));
        int windowSize = 14;
        int windowSpacing = 20;
        int startX = x + 18;
        int startY = y + 28;
        
        for (int i = 0; i < Math.min(building.getLevel(), 4); i++) {
            for (int j = 0; j < 2; j++) {
                g2d.fillRect(
                    startX + j * windowSpacing,
                    startY + i * windowSpacing,
                    windowSize,
                    windowSize
                );
                
                // 窗户边框
                g2d.setColor(new Color(70, 130, 180));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRect(
                    startX + j * windowSpacing,
                    startY + i * windowSpacing,
                    windowSize,
                    windowSize
                );
                
                // 窗户十字线
                g2d.drawLine(
                    startX + j * windowSpacing + windowSize / 2,
                    startY + i * windowSpacing,
                    startX + j * windowSpacing + windowSize / 2,
                    startY + i * windowSpacing + windowSize
                );
                g2d.drawLine(
                    startX + j * windowSpacing,
                    startY + i * windowSpacing + windowSize / 2,
                    startX + j * windowSpacing + windowSize,
                    startY + i * windowSpacing + windowSize / 2
                );
                
                g2d.setColor(new Color(135, 206, 250));
            }
        }
        
        // 门
        g2d.setColor(new Color(101, 67, 33));
        g2d.fillRect(x + CELL_SIZE / 2 - 10, y + CELL_SIZE - 28, 20, 28);
        
        // 门把手
        g2d.setColor(new Color(255, 215, 0));
        g2d.fillOval(x + CELL_SIZE / 2 + 5, y + CELL_SIZE - 15, 4, 4);
        
        // 门边框
        g2d.setColor(new Color(60, 40, 20));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x + CELL_SIZE / 2 - 10, y + CELL_SIZE - 28, 20, 28);
        g2d.setStroke(new BasicStroke(1));
    }

    private void drawShopBuilding(Graphics2D g2d, Building building, int x, int y) {
        // 招牌
        g2d.setColor(new Color(255, 50, 50, 220));
        g2d.fillRect(x + 8, y + 8, CELL_SIZE - 16, 20);
        
        // 招牌边框
        g2d.setColor(new Color(200, 0, 0));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x + 8, y + 8, CELL_SIZE - 16, 20);
        g2d.setStroke(new BasicStroke(1));
        
        // 招牌文字
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 14));
        FontMetrics fm = g2d.getFontMetrics();
        String shopName = "商店";
        int textWidth = fm.stringWidth(shopName);
        g2d.drawString(shopName, x + CELL_SIZE / 2 - textWidth / 2, y + 24);
        
        // 橱窗
        g2d.setColor(new Color(135, 206, 250, 200));
        g2d.fillRect(x + 10, y + 32, CELL_SIZE - 20, 35);
        
        // 橱窗边框
        g2d.setColor(new Color(70, 130, 180));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x + 10, y + 32, CELL_SIZE - 20, 35);
        g2d.setStroke(new BasicStroke(1));
        
        // 橱窗里的商品
        Color[] itemColors = {
            new Color(255, 105, 180),
            new Color(50, 205, 50),
            new Color(255, 165, 0),
            new Color(138, 43, 226),
            new Color(0, 191, 255)
        };
        
        for (int i = 0; i < Math.min(building.getLevel() * 2, 5); i++) {
            int itemX = x + 15 + i * 14;
            int itemY = y + 38;
            
            g2d.setColor(itemColors[i % itemColors.length]);
            g2d.fillRect(itemX, itemY, 10, 20);
            
            // 商品高光
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.fillRect(itemX + 2, itemY + 2, 3, 6);
        }
        
        // 入口
        g2d.setColor(new Color(70, 130, 180));
        g2d.fillRect(x + CELL_SIZE / 2 - 12, y + CELL_SIZE - 22, 24, 22);
        
        // 入口边框
        g2d.setColor(new Color(40, 80, 120));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x + CELL_SIZE / 2 - 12, y + CELL_SIZE - 22, 24, 22);
        g2d.setStroke(new BasicStroke(1));
    }

    private void drawPowerStationBuilding(Graphics2D g2d, Building building, int x, int y) {
        // 主体建筑
        g2d.setColor(new Color(105, 105, 105));
        g2d.fillRect(x + 8, y + 25, CELL_SIZE - 16, CELL_SIZE - 30);
        
        // 主体边框
        g2d.setColor(new Color(70, 70, 70));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x + 8, y + 25, CELL_SIZE - 16, CELL_SIZE - 30);
        g2d.setStroke(new BasicStroke(1));
        
        // 窗户
        g2d.setColor(new Color(255, 255, 150));
        for (int i = 0; i < 3; i++) {
            int windowX = x + 15 + i * 20;
            g2d.fillRect(windowX, y + 35, 12, 12);
        }
        
        // 烟囱
        int chimneyCount = Math.min(building.getLevel(), 4);
        int chimneyWidth = 12;
        int chimneySpacing = (CELL_SIZE - 20 - chimneyCount * chimneyWidth) / (chimneyCount + 1);
        
        for (int i = 0; i < chimneyCount; i++) {
            int chimneyX = x + 10 + chimneySpacing + i * (chimneyWidth + chimneySpacing);
            
            // 烟囱主体
            g2d.setColor(new Color(139, 69, 19));
            g2d.fillRect(chimneyX, y + 8, chimneyWidth, 22);
            
            // 烟囱边框
            g2d.setColor(new Color(101, 67, 33));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(chimneyX, y + 8, chimneyWidth, 22);
            g2d.setStroke(new BasicStroke(1));
            
            // 烟雾动画效果
            long time = System.currentTimeMillis();
            int smokeOffset = (int)((time / 100) % 20);
            
            // 多层烟雾
            for (int layer = 0; layer < 3; layer++) {
                int alpha = 150 - layer * 40;
                int size = 8 + layer * 3;
                int yOffset = -3 - layer * 4 - (smokeOffset * layer) / 5;
                
                g2d.setColor(new Color(169, 169, 169, alpha));
                g2d.fillOval(
                    chimneyX - size / 2 + chimneyWidth / 2,
                    y + yOffset,
                    size,
                    size
                );
            }
        }
        
        // 闪电图标
        g2d.setColor(Color.YELLOW);
        g2d.setFont(new Font("Dialog", Font.BOLD, 20));
        g2d.drawString("⚡", x + CELL_SIZE / 2 - 10, y + CELL_SIZE - 10);
    }

    private void drawStars(Graphics2D g2d, int level, int x, int y) {
        g2d.setColor(new Color(255, 215, 0));
        g2d.setFont(new Font("Dialog", Font.BOLD, 12));
        for (int i = 0; i < level; i++) {
            g2d.drawString("★", x + i * 12, y);
        }
        
        // 空星星
        g2d.setColor(new Color(200, 200, 200));
        for (int i = level; i < 5; i++) {
            g2d.drawString("☆", x + i * 12, y);
        }
    }

    private void drawPeople(Graphics2D g2d) {
        List<Person> people = gameEngine.getPeople();
        
        for (Person person : people) {
            if (person.isInsideBuilding()) {
                continue;
            }
            
            int px = person.getX();
            int py = person.getY();
            
            px = Math.max(0, Math.min(px, getWidth() - 1));
            py = Math.max(0, Math.min(py, getHeight() - 1));
            
            drawPerson(g2d, px, py, person.getColor());
        }
    }

    private void drawPerson(Graphics2D g2d, int x, int y, Color color) {
        // 人物阴影
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillOval(x - 6, y + 10, 12, 4);
        
        // 头部（更大更明显）
        g2d.setColor(new Color(255, 220, 180));
        g2d.fillOval(x - 5, y - 10, 10, 10);
        
        // 头部边框
        g2d.setColor(new Color(200, 160, 120));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawOval(x - 5, y - 10, 10, 10);
        
        // 眼睛
        g2d.setColor(Color.BLACK);
        g2d.fillOval(x - 3, y - 7, 2, 2);
        g2d.fillOval(x + 1, y - 7, 2, 2);
        
        // 身体（更大更鲜明）
        g2d.setColor(color);
        g2d.fillRect(x - 4, y, 8, 12);
        
        // 身体边框
        g2d.setColor(color.darker());
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRect(x - 4, y, 8, 12);
        
        // 简单的腿部
        g2d.setColor(new Color(70, 70, 70));
        g2d.fillRect(x - 3, y + 12, 2, 4);
        g2d.fillRect(x + 1, y + 12, 2, 4);
    }

    public void setSelectedCell(int row, int col) {
        this.selectedRow = row;
        this.selectedCol = col;
        repaint();
    }

    public void clearSelection() {
        this.selectedRow = -1;
        this.selectedCol = -1;
        repaint();
    }
}
