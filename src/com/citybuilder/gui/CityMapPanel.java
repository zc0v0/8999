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
    private static final int CELL_SIZE = 70;
    private static final int STREET_WIDTH = 10;
    private static final int TOTAL_CELL_SIZE = CELL_SIZE + STREET_WIDTH;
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
        setBackground(new Color(200, 200, 200));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    private void handleMouseClick(int x, int y) {
        // 检查是否点击在建筑区域（不是街道上）
        int col = (x - STREET_WIDTH) / TOTAL_CELL_SIZE;
        int row = (y - STREET_WIDTH) / TOTAL_CELL_SIZE;
        
        int cellX = (x - STREET_WIDTH) % TOTAL_CELL_SIZE;
        int cellY = (y - STREET_WIDTH) % TOTAL_CELL_SIZE;
        
        // 只有点击在建筑区域（不是街道）才处理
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
        
        // 绘制街道背景
        g2d.setColor(new Color(100, 100, 100));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // 绘制道路标记
        drawRoadMarkings(g2d);
        
        // 绘制建筑区域
        drawBuildings(g2d);
        
        // 绘制人物
        drawPeople(g2d);
    }

    private void drawRoadMarkings(Graphics2D g2d) {
        g2d.setColor(new Color(255, 255, 0, 150));
        
        // 绘制横向街道的虚线
        for (int row = 0; row <= GRID_SIZE; row++) {
            int y = row * TOTAL_CELL_SIZE;
            for (int x = 0; x < getWidth(); x += 20) {
                g2d.fillRect(x, y + STREET_WIDTH / 2 - 2, 10, 4);
            }
        }
        
        // 绘制纵向街道的虚线
        for (int col = 0; col <= GRID_SIZE; col++) {
            int x = col * TOTAL_CELL_SIZE;
            for (int y = 0; y < getHeight(); y += 20) {
                g2d.fillRect(x + STREET_WIDTH / 2 - 2, y, 4, 10);
            }
        }
        
        // 绘制人行道
        g2d.setColor(new Color(210, 180, 140));
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int x = col * TOTAL_CELL_SIZE;
                int y = row * TOTAL_CELL_SIZE;
                g2d.fillRect(x, y, TOTAL_CELL_SIZE, 3);
                g2d.fillRect(x, y, 3, TOTAL_CELL_SIZE);
                g2d.fillRect(x, y + TOTAL_CELL_SIZE - 3, TOTAL_CELL_SIZE, 3);
                g2d.fillRect(x + TOTAL_CELL_SIZE - 3, y, 3, TOTAL_CELL_SIZE);
            }
        }
    }

    private void drawBuildings(Graphics2D g2d) {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int x = col * TOTAL_CELL_SIZE + STREET_WIDTH;
                int y = row * TOTAL_CELL_SIZE + STREET_WIDTH;
                
                Building building = gameEngine.getBuilding(row, col);
                
                // 绘制建筑区域背景（空地）
                if (building == null) {
                    g2d.setColor(new Color(144, 238, 144, 100));
                    g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    g2d.setColor(new Color(34, 139, 34));
                    g2d.drawRect(x, y, CELL_SIZE, CELL_SIZE);
                    
                    // 绘制草地纹理
                    g2d.setColor(new Color(50, 150, 50, 50));
                    for (int i = 0; i < 5; i++) {
                        int grassX = x + 5 + (int)(Math.random() * (CELL_SIZE - 10));
                        int grassY = y + 5 + (int)(Math.random() * (CELL_SIZE - 10));
                        g2d.fillOval(grassX, grassY, 3, 3);
                    }
                } else {
                    // 绘制建筑
                    drawBuilding(g2d, building, x, y, row, col);
                }
                
                // 绘制选中边框
                if (row == selectedRow && col == selectedCol) {
                    g2d.setColor(Color.RED);
                    g2d.setStroke(new BasicStroke(3));
                    g2d.drawRect(x - 1, y - 1, CELL_SIZE + 2, CELL_SIZE + 2);
                    g2d.setStroke(new BasicStroke(1));
                }
            }
        }
    }

    private void drawBuilding(Graphics2D g2d, Building building, int x, int y, int row, int col) {
        // 建筑阴影
        g2d.setColor(new Color(0, 0, 0, 50));
        g2d.fillRect(x + 3, y + 3, CELL_SIZE, CELL_SIZE);
        
        // 建筑主体
        g2d.setColor(building.getColor());
        g2d.fillRect(x, y, CELL_SIZE, CELL_SIZE);
        
        // 建筑边框
        g2d.setColor(building.getColor().darker());
        g2d.drawRect(x, y, CELL_SIZE, CELL_SIZE);
        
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
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 10));
        FontMetrics fm = g2d.getFontMetrics();
        String levelText = "Lv." + building.getLevel();
        int textWidth = fm.stringWidth(levelText);
        g2d.drawString(levelText, x + CELL_SIZE - textWidth - 3, y + CELL_SIZE - 3);
        
        // 绘制星星表示等级
        drawStars(g2d, building.getLevel(), x + 5, y + 5);
    }

    private void drawResidentialBuilding(Graphics2D g2d, Building building, int x, int y) {
        // 屋顶
        g2d.setColor(new Color(139, 69, 19));
        int[] roofX = {x + 5, x + CELL_SIZE / 2, x + CELL_SIZE - 5};
        int[] roofY = {y + 15, y + 5, y + 15};
        g2d.fillPolygon(roofX, roofY, 3);
        
        // 窗户
        g2d.setColor(new Color(135, 206, 250));
        int windowSize = 10;
        int windowSpacing = 15;
        int startX = x + 15;
        int startY = y + 25;
        
        for (int i = 0; i < Math.min(building.getLevel(), 3); i++) {
            for (int j = 0; j < 2; j++) {
                g2d.fillRect(
                    startX + j * windowSpacing,
                    startY + i * windowSpacing,
                    windowSize,
                    windowSize
                );
            }
        }
        
        // 门
        g2d.setColor(new Color(101, 67, 33));
        g2d.fillRect(x + CELL_SIZE / 2 - 6, y + CELL_SIZE - 20, 12, 20);
        g2d.setColor(new Color(255, 215, 0));
        g2d.fillOval(x + CELL_SIZE / 2 + 2, y + CELL_SIZE - 12, 3, 3);
    }

    private void drawShopBuilding(Graphics2D g2d, Building building, int x, int y) {
        // 招牌
        g2d.setColor(new Color(255, 0, 0, 180));
        g2d.fillRect(x + 5, y + 5, CELL_SIZE - 10, 15);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 10));
        g2d.drawString("商店", x + CELL_SIZE / 2 - 15, y + 17);
        
        // 橱窗
        g2d.setColor(new Color(135, 206, 250));
        g2d.fillRect(x + 8, y + 25, CELL_SIZE - 16, 25);
        
        // 橱窗里的商品
        g2d.setColor(new Color(255, 105, 180));
        for (int i = 0; i < building.getLevel(); i++) {
            int itemX = x + 12 + i * 12;
            int itemY = y + 30;
            g2d.fillRect(itemX, itemY, 8, 15);
            g2d.setColor(new Color(255, 192, 203));
            g2d.fillRect(itemX + 2, itemY + 2, 4, 4);
            g2d.setColor(new Color(255, 105, 180));
        }
        
        // 入口
        g2d.setColor(new Color(70, 130, 180));
        g2d.fillRect(x + CELL_SIZE / 2 - 8, y + CELL_SIZE - 18, 16, 18);
    }

    private void drawPowerStationBuilding(Graphics2D g2d, Building building, int x, int y) {
        // 主体建筑
        g2d.setColor(new Color(105, 105, 105));
        g2d.fillRect(x + 5, y + 20, CELL_SIZE - 10, CELL_SIZE - 25);
        
        // 烟囱
        int chimneyCount = Math.min(building.getLevel(), 3);
        int chimneyWidth = 10;
        int chimneySpacing = (CELL_SIZE - 20 - chimneyCount * chimneyWidth) / (chimneyCount + 1);
        
        for (int i = 0; i < chimneyCount; i++) {
            int chimneyX = x + 10 + chimneySpacing + i * (chimneyWidth + chimneySpacing);
            g2d.setColor(new Color(139, 69, 19));
            g2d.fillRect(chimneyX, y + 5, chimneyWidth, 20);
            
            // 烟雾
            g2d.setColor(new Color(169, 169, 169, 100));
            g2d.fillOval(chimneyX - 2, y, chimneyWidth + 4, 8);
        }
        
        // 闪电图标
        g2d.setColor(Color.YELLOW);
        g2d.setFont(new Font("Dialog", Font.BOLD, 16));
        g2d.drawString("⚡", x + CELL_SIZE / 2 - 8, y + CELL_SIZE - 8);
    }

    private void drawStars(Graphics2D g2d, int level, int x, int y) {
        g2d.setColor(new Color(255, 215, 0));
        g2d.setFont(new Font("Dialog", Font.PLAIN, 8));
        for (int i = 0; i < level; i++) {
            g2d.drawString("★", x + i * 8, y);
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
            
            // 确保人物在街道上
            px = Math.max(0, Math.min(px, getWidth() - 1));
            py = Math.max(0, Math.min(py, getHeight() - 1));
            
            // 绘制人物
            drawPerson(g2d, px, py, person.getColor());
        }
    }

    private void drawPerson(Graphics2D g2d, int x, int y, Color color) {
        // 头部
        g2d.setColor(new Color(255, 228, 181));
        g2d.fillOval(x - 3, y - 6, 6, 6);
        
        // 身体
        g2d.setColor(color);
        g2d.fillRect(x - 2, y, 4, 6);
        
        // 简单的阴影效果
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fillOval(x - 3, y + 6, 6, 2);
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
