package com.citybuilder.gui;

import com.citybuilder.model.Building;
import com.citybuilder.model.GameEngine;
import com.citybuilder.model.ResidentialBuilding;
import com.citybuilder.model.ShopBuilding;
import com.citybuilder.model.PowerStationBuilding;
import com.citybuilder.model.Resources;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CityBuilderGUI extends JFrame {
    private GameEngine gameEngine;
    private JPanel gridPanel;
    private JLabel moneyLabel;
    private JLabel populationLabel;
    private JLabel powerLabel;
    private JLabel incomeLabel;
    private JLabel turnLabel;
    private JTextArea eventLogArea;
    private JButton[] buildingButtons;
    private JButton upgradeButton;
    private JButton demolishButton;
    private JButton nextTurnButton;
    private int selectedRow;
    private int selectedCol;
    private Class<? extends Building> selectedBuildingType;

    private static final int CELL_SIZE = 60;
    private static final int GRID_SIZE = 8;

    public CityBuilderGUI() {
        gameEngine = new GameEngine();
        selectedRow = -1;
        selectedCol = -1;
        selectedBuildingType = null;

        initializeUI();
        updateDisplay();
    }

    private void initializeUI() {
        setTitle("城市建设模拟游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLayout(new BorderLayout(10, 10));

        // 顶部资源面板
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // 中间游戏区域
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 左侧控制面板
        JPanel leftPanel = createLeftPanel();
        centerPanel.add(leftPanel, BorderLayout.WEST);

        // 中间网格面板
        gridPanel = createGridPanel();
        centerPanel.add(gridPanel, BorderLayout.CENTER);

        // 右侧事件日志
        JPanel rightPanel = createRightPanel();
        centerPanel.add(rightPanel, BorderLayout.EAST);

        add(centerPanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder("城市状态"));
        topPanel.setBackground(new Color(240, 248, 255));

        Font labelFont = new Font("微软雅黑", Font.BOLD, 14);

        turnLabel = new JLabel("回合: 1");
        turnLabel.setFont(labelFont);

        moneyLabel = new JLabel("💰 资金: 1000");
        moneyLabel.setFont(labelFont);
        moneyLabel.setForeground(new Color(0, 100, 0));

        populationLabel = new JLabel("👥 人口: 0");
        populationLabel.setFont(labelFont);
        populationLabel.setForeground(new Color(0, 0, 139));

        powerLabel = new JLabel("⚡ 电力: 0/0");
        powerLabel.setFont(labelFont);

        incomeLabel = new JLabel("📊 每回合收入: 0");
        incomeLabel.setFont(labelFont);
        incomeLabel.setForeground(new Color(139, 69, 19));

        topPanel.add(turnLabel);
        topPanel.add(moneyLabel);
        topPanel.add(populationLabel);
        topPanel.add(powerLabel);
        topPanel.add(incomeLabel);

        return topPanel;
    }

    private JPanel createLeftPanel() {
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createTitledBorder("建筑选择"));
        leftPanel.setPreferredSize(new Dimension(180, 0));

        buildingButtons = new JButton[3];

        // 住宅按钮
        JButton residentialButton = new JButton("🏠 住宅 (100)");
        residentialButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        residentialButton.setBackground(ResidentialBuilding.LEVEL_COLORS[0]);
        residentialButton.setToolTipText("人口: +10, 耗电: +5/级");
        residentialButton.addActionListener(e -> {
            selectedBuildingType = ResidentialBuilding.class;
            clearBuildingSelection();
            residentialButton.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        });
        buildingButtons[0] = residentialButton;

        // 商店按钮
        JButton shopButton = new JButton("🏪 商店 (200)");
        shopButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        shopButton.setBackground(ShopBuilding.LEVEL_COLORS[0]);
        shopButton.setToolTipText("收入: +15, 耗电: +10/级");
        shopButton.addActionListener(e -> {
            selectedBuildingType = ShopBuilding.class;
            clearBuildingSelection();
            shopButton.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        });
        buildingButtons[1] = shopButton;

        // 发电站按钮
        JButton powerStationButton = new JButton("⚡ 发电站 (500)");
        powerStationButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        powerStationButton.setBackground(PowerStationBuilding.LEVEL_COLORS[0]);
        powerStationButton.setToolTipText("发电: +50/级");
        powerStationButton.addActionListener(e -> {
            selectedBuildingType = PowerStationBuilding.class;
            clearBuildingSelection();
            powerStationButton.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        });
        buildingButtons[2] = powerStationButton;

        // 添加按钮到面板
        for (JButton button : buildingButtons) {
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setMaximumSize(new Dimension(160, 40));
            button.setMinimumSize(new Dimension(160, 40));
            button.setPreferredSize(new Dimension(160, 40));
            leftPanel.add(button);
            leftPanel.add(Box.createVerticalStrut(10));
        }

        // 分隔线
        leftPanel.add(Box.createVerticalStrut(20));
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(160, 5));
        leftPanel.add(separator);
        leftPanel.add(Box.createVerticalStrut(20));

        // 操作按钮
        upgradeButton = new JButton("⬆️ 升级建筑");
        upgradeButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        upgradeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        upgradeButton.setMaximumSize(new Dimension(160, 40));
        upgradeButton.setEnabled(false);
        upgradeButton.addActionListener(e -> upgradeSelectedBuilding());
        leftPanel.add(upgradeButton);
        leftPanel.add(Box.createVerticalStrut(10));

        demolishButton = new JButton("🗑️ 拆除建筑");
        demolishButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        demolishButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        demolishButton.setMaximumSize(new Dimension(160, 40));
        demolishButton.setEnabled(false);
        demolishButton.addActionListener(e -> demolishSelectedBuilding());
        leftPanel.add(demolishButton);

        return leftPanel;
    }

    private JPanel createGridPanel() {
        JPanel gridPanel = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE, 2, 2));
        gridPanel.setBorder(BorderFactory.createTitledBorder("城市地图"));
        gridPanel.setBackground(new Color(230, 230, 230));

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                JPanel cell = createCell(i, j);
                gridPanel.add(cell);
            }
        }

        return gridPanel;
    }

    private JPanel createCell(int row, int col) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1));
        cell.setBackground(Color.WHITE);
        cell.setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));

        cell.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleCellClick(row, col);
            }
        });

        updateCellDisplay(cell, row, col);
        return cell;
    }

    private void updateCellDisplay(JPanel cell, int row, int col) {
        cell.removeAll();
        Building building = gameEngine.getBuilding(row, col);

        if (building != null) {
            cell.setBackground(building.getColor());
            
            // 建筑图标
            JLabel iconLabel = new JLabel();
            iconLabel.setFont(new Font("Dialog", Font.PLAIN, 20));
            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
            iconLabel.setVerticalAlignment(SwingConstants.CENTER);
            
            if (building instanceof ResidentialBuilding) {
                iconLabel.setText("🏠");
            } else if (building instanceof ShopBuilding) {
                iconLabel.setText("🏪");
            } else if (building instanceof PowerStationBuilding) {
                iconLabel.setText("⚡");
            }
            
            // 等级标签
            JLabel levelLabel = new JLabel("Lv." + building.getLevel());
            levelLabel.setFont(new Font("微软雅黑", Font.BOLD, 10));
            levelLabel.setHorizontalAlignment(SwingConstants.CENTER);
            
            cell.add(iconLabel, BorderLayout.CENTER);
            cell.add(levelLabel, BorderLayout.SOUTH);
        } else {
            cell.setBackground(Color.WHITE);
        }

        // 选中状态
        if (row == selectedRow && col == selectedCol) {
            cell.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
        } else {
            cell.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1));
        }

        cell.revalidate();
        cell.repaint();
    }

    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("事件日志"));
        rightPanel.setPreferredSize(new Dimension(200, 0));

        eventLogArea = new JTextArea();
        eventLogArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        eventLogArea.setEditable(false);
        eventLogArea.setLineWrap(true);
        eventLogArea.setWrapStyleWord(true);
        eventLogArea.setBackground(new Color(248, 248, 255));

        JScrollPane scrollPane = new JScrollPane(eventLogArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        return rightPanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        nextTurnButton = new JButton("➡️ 下一回合");
        nextTurnButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nextTurnButton.setBackground(new Color(100, 180, 255));
        nextTurnButton.setPreferredSize(new Dimension(150, 40));
        nextTurnButton.addActionListener(e -> {
            gameEngine.nextTurn();
            updateDisplay();
        });

        JButton helpButton = new JButton("❓ 帮助");
        helpButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        helpButton.setPreferredSize(new Dimension(100, 40));
        helpButton.addActionListener(e -> showHelp());

        bottomPanel.add(nextTurnButton);
        bottomPanel.add(helpButton);

        return bottomPanel;
    }

    private void handleCellClick(int row, int col) {
        selectedRow = row;
        selectedCol = col;

        Building building = gameEngine.getBuilding(row, col);

        // 如果选中建筑类型，尝试建造
        if (selectedBuildingType != null && building == null) {
            if (gameEngine.getResources().hasEnoughPower() || selectedBuildingType == PowerStationBuilding.class) {
                try {
                    Building newBuilding = selectedBuildingType.getDeclaredConstructor().newInstance();
                    if (gameEngine.buildBuilding(row, col, newBuilding)) {
                        clearBuildingSelection();
                        updateDisplay();
                    } else {
                        JOptionPane.showMessageDialog(this, "建造失败！请检查资金是否充足。", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                JOptionPane.showMessageDialog(this, "电力不足！请先建造发电站。", "警告", JOptionPane.WARNING_MESSAGE);
            }
        }

        // 更新按钮状态
        upgradeButton.setEnabled(building != null && building.canUpgrade());
        demolishButton.setEnabled(building != null);

        updateGridDisplay();
    }

    private void upgradeSelectedBuilding() {
        if (selectedRow >= 0 && selectedCol >= 0) {
            if (gameEngine.upgradeBuilding(selectedRow, selectedCol)) {
                updateDisplay();
            } else {
                JOptionPane.showMessageDialog(this, "升级失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void demolishSelectedBuilding() {
        if (selectedRow >= 0 && selectedCol >= 0) {
            int result = JOptionPane.showConfirmDialog(this, 
                "确定要拆除这个建筑吗？将获得50%退款。", 
                "确认拆除", 
                JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
                if (gameEngine.demolishBuilding(selectedRow, selectedCol)) {
                    selectedRow = -1;
                    selectedCol = -1;
                    upgradeButton.setEnabled(false);
                    demolishButton.setEnabled(false);
                    updateDisplay();
                }
            }
        }
    }

    private void clearBuildingSelection() {
        selectedBuildingType = null;
        for (JButton button : buildingButtons) {
            button.setBorder(UIManager.getBorder("Button.border"));
        }
    }

    private void updateDisplay() {
        Resources resources = gameEngine.getResources();
        turnLabel.setText("回合: " + gameEngine.getTurn());
        moneyLabel.setText("💰 资金: " + resources.getMoney());
        populationLabel.setText("👥 人口: " + resources.getPopulation());
        
        int netPower = resources.getNetPower();
        if (netPower >= 0) {
            powerLabel.setText("⚡ 电力: " + resources.getPowerProduction() + "/" + resources.getPowerConsumption() + " (+" + netPower + ")");
            powerLabel.setForeground(new Color(0, 100, 0));
        } else {
            powerLabel.setText("⚡ 电力: " + resources.getPowerProduction() + "/" + resources.getPowerConsumption() + " (" + netPower + ")");
            powerLabel.setForeground(Color.RED);
        }
        
        incomeLabel.setText("📊 每回合收入: " + resources.getIncomePerTurn());

        updateGridDisplay();
        updateEventLog();
    }

    private void updateGridDisplay() {
        Component[] components = gridPanel.getComponents();
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                int index = i * GRID_SIZE + j;
                if (index < components.length && components[index] instanceof JPanel) {
                    updateCellDisplay((JPanel) components[index], i, j);
                }
            }
        }
    }

    private void updateEventLog() {
        StringBuilder logText = new StringBuilder();
        for (String event : gameEngine.getEventLog()) {
            logText.append(event).append("\n\n");
        }
        eventLogArea.setText(logText.toString());
    }

    private void showHelp() {
        String helpText = """
            🏙️ 城市建设模拟游戏 帮助

            🎮 游戏说明：
            - 选择左侧建筑，点击地图空白格子建造
            - 点击已有建筑可以升级或拆除
            - 点击"下一回合"结算资源

            🏠 住宅：
            - 造价：100
            - 每级人口：+10
            - 每级耗电：+5

            🏪 商店：
            - 造价：200
            - 每级收入：+15
            - 每级耗电：+10

            ⚡ 发电站：
            - 造价：500
            - 每级发电：+50

            ⚠️ 注意：
            - 电力不足时无法建造新建筑（发电站除外）
            - 升级费用每次增加50%
            - 拆除建筑获得50%退款
            """;
        
        JOptionPane.showMessageDialog(this, helpText, "游戏帮助", JOptionPane.INFORMATION_MESSAGE);
    }
}
