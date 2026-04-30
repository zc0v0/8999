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
    private CityMapPanel cityMapPanel;
    private JLabel moneyLabel;
    private JLabel populationLabel;
    private JLabel powerLabel;
    private JLabel incomeLabel;
    private JLabel turnLabel;
    private JLabel peopleLabel;
    private JTextArea eventLogArea;
    private JButton[] buildingButtons;
    private JButton upgradeButton;
    private JButton demolishButton;
    private JButton nextTurnButton;
    private int selectedRow;
    private int selectedCol;
    private Class<? extends Building> selectedBuildingType;
    private Timer animationTimer;

    private static final int GRID_SIZE = 8;

    public CityBuilderGUI() {
        gameEngine = new GameEngine();
        selectedRow = -1;
        selectedCol = -1;
        selectedBuildingType = null;

        initializeUI();
        startAnimation();
        updateDisplay();
    }

    private void initializeUI() {
        setTitle("🏙️ 城市建设模拟游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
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

        // 中间地图面板
        cityMapPanel = new CityMapPanel(gameEngine, this);
        JScrollPane mapScrollPane = new JScrollPane(cityMapPanel);
        mapScrollPane.setBorder(BorderFactory.createTitledBorder("🗺️ 城市地图"));
        mapScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mapScrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        centerPanel.add(mapScrollPane, BorderLayout.CENTER);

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
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 2),
            "📊 城市状态",
            TitledBorder.CENTER,
            TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 14),
            new Color(70, 130, 180)
        ));
        topPanel.setBackground(new Color(240, 248, 255));

        Font labelFont = new Font("微软雅黑", Font.BOLD, 13);

        turnLabel = new JLabel("📅 回合: 1");
        turnLabel.setFont(labelFont);

        moneyLabel = new JLabel("💰 资金: 1000");
        moneyLabel.setFont(labelFont);
        moneyLabel.setForeground(new Color(0, 100, 0));

        populationLabel = new JLabel("👥 人口: 0");
        populationLabel.setFont(labelFont);
        populationLabel.setForeground(new Color(0, 0, 139));

        peopleLabel = new JLabel("🚶 行人: 0");
        peopleLabel.setFont(labelFont);
        peopleLabel.setForeground(new Color(138, 43, 226));

        powerLabel = new JLabel("⚡ 电力: 0/0");
        powerLabel.setFont(labelFont);

        incomeLabel = new JLabel("📈 每回合收入: 0");
        incomeLabel.setFont(labelFont);
        incomeLabel.setForeground(new Color(139, 69, 19));

        topPanel.add(turnLabel);
        topPanel.add(moneyLabel);
        topPanel.add(populationLabel);
        topPanel.add(peopleLabel);
        topPanel.add(powerLabel);
        topPanel.add(incomeLabel);

        return topPanel;
    }

    private JPanel createLeftPanel() {
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(60, 179, 113), 2),
            "🏗️ 建筑选择",
            TitledBorder.CENTER,
            TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 14),
            new Color(60, 179, 113)
        ));
        leftPanel.setPreferredSize(new Dimension(200, 0));
        leftPanel.setBackground(new Color(245, 255, 250));

        buildingButtons = new JButton[3];

        // 住宅按钮
        JButton residentialButton = new JButton("🏠 住宅 (100)");
        residentialButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        residentialButton.setBackground(ResidentialBuilding.LEVEL_COLORS[0]);
        residentialButton.setToolTipText("<html>人口: +10/级<br>耗电: +5/级</html>");
        residentialButton.setFocusPainted(false);
        residentialButton.addActionListener(e -> {
            selectedBuildingType = ResidentialBuilding.class;
            clearBuildingSelection();
            residentialButton.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
        });
        buildingButtons[0] = residentialButton;

        // 商店按钮
        JButton shopButton = new JButton("🏪 商店 (200)");
        shopButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        shopButton.setBackground(ShopBuilding.LEVEL_COLORS[0]);
        shopButton.setToolTipText("<html>收入: +15/级<br>耗电: +10/级</html>");
        shopButton.setFocusPainted(false);
        shopButton.addActionListener(e -> {
            selectedBuildingType = ShopBuilding.class;
            clearBuildingSelection();
            shopButton.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
        });
        buildingButtons[1] = shopButton;

        // 发电站按钮
        JButton powerStationButton = new JButton("⚡ 发电站 (500)");
        powerStationButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        powerStationButton.setBackground(PowerStationBuilding.LEVEL_COLORS[0]);
        powerStationButton.setToolTipText("<html>发电: +50/级</html>");
        powerStationButton.setFocusPainted(false);
        powerStationButton.addActionListener(e -> {
            selectedBuildingType = PowerStationBuilding.class;
            clearBuildingSelection();
            powerStationButton.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
        });
        buildingButtons[2] = powerStationButton;

        // 添加按钮到面板
        for (JButton button : buildingButtons) {
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setMaximumSize(new Dimension(180, 45));
            button.setMinimumSize(new Dimension(180, 45));
            button.setPreferredSize(new Dimension(180, 45));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            leftPanel.add(button);
            leftPanel.add(Box.createVerticalStrut(12));
        }

        // 分隔线
        leftPanel.add(Box.createVerticalStrut(15));
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(180, 5));
        separator.setForeground(new Color(100, 100, 100));
        leftPanel.add(separator);
        leftPanel.add(Box.createVerticalStrut(15));

        // 操作按钮
        upgradeButton = new JButton("⬆️ 升级建筑");
        upgradeButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        upgradeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        upgradeButton.setMaximumSize(new Dimension(180, 40));
        upgradeButton.setEnabled(false);
        upgradeButton.setBackground(new Color(173, 216, 230));
        upgradeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        upgradeButton.addActionListener(e -> upgradeSelectedBuilding());
        leftPanel.add(upgradeButton);
        leftPanel.add(Box.createVerticalStrut(10));

        demolishButton = new JButton("🗑️ 拆除建筑");
        demolishButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        demolishButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        demolishButton.setMaximumSize(new Dimension(180, 40));
        demolishButton.setEnabled(false);
        demolishButton.setBackground(new Color(255, 182, 193));
        demolishButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        demolishButton.addActionListener(e -> demolishSelectedBuilding());
        leftPanel.add(demolishButton);

        // 垂直胶水
        leftPanel.add(Box.createVerticalGlue());

        return leftPanel;
    }

    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(255, 165, 0), 2),
            "📝 事件日志",
            TitledBorder.CENTER,
            TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 14),
            new Color(255, 165, 0)
        ));
        rightPanel.setPreferredSize(new Dimension(220, 0));
        rightPanel.setBackground(new Color(255, 250, 240));

        eventLogArea = new JTextArea();
        eventLogArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        eventLogArea.setEditable(false);
        eventLogArea.setLineWrap(true);
        eventLogArea.setWrapStyleWord(true);
        eventLogArea.setBackground(new Color(255, 253, 245));
        eventLogArea.setMargin(new Insets(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(eventLogArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(null);
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        return rightPanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.setBackground(new Color(245, 245, 245));

        nextTurnButton = new JButton("➡️ 下一回合");
        nextTurnButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nextTurnButton.setBackground(new Color(100, 180, 255));
        nextTurnButton.setPreferredSize(new Dimension(160, 45));
        nextTurnButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nextTurnButton.setFocusPainted(false);
        nextTurnButton.addActionListener(e -> {
            gameEngine.nextTurn();
            updateDisplay();
        });

        JButton helpButton = new JButton("❓ 帮助");
        helpButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        helpButton.setPreferredSize(new Dimension(100, 45));
        helpButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        helpButton.setFocusPainted(false);
        helpButton.addActionListener(e -> showHelp());

        bottomPanel.add(nextTurnButton);
        bottomPanel.add(helpButton);

        return bottomPanel;
    }

    private void startAnimation() {
        animationTimer = new Timer(50, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gameEngine.updatePeople();
                if (cityMapPanel != null) {
                    cityMapPanel.repaint();
                }
                updatePeopleLabel();
            }
        });
        animationTimer.start();
    }

    private void updatePeopleLabel() {
        if (peopleLabel != null) {
            int totalPeople = gameEngine.getPeople().size();
            int insidePeople = (int) gameEngine.getPeople().stream()
                .filter(p -> p.isInsideBuilding())
                .count();
            int walkingPeople = totalPeople - insidePeople;
            peopleLabel.setText("🚶 行人: " + walkingPeople + "/" + totalPeople);
        }
    }

    public void handleCellClick(int row, int col) {
        selectedRow = row;
        selectedCol = col;

        Building building = gameEngine.getBuilding(row, col);

        // 如果选中建筑类型，尝试建造
        if (selectedBuildingType != null && building == null) {
            try {
                Building newBuilding = selectedBuildingType.getDeclaredConstructor().newInstance();
                if (gameEngine.getResources().canBuildWithPower(newBuilding)) {
                    if (gameEngine.buildBuilding(row, col, newBuilding)) {
                        clearBuildingSelection();
                        updateDisplay();
                    } else {
                        JOptionPane.showMessageDialog(this, "建造失败！请检查资金是否充足。", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "电力不足！请先建造发电站或升级现有发电站。", "警告", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // 更新按钮状态
        upgradeButton.setEnabled(building != null && building.canUpgrade());
        demolishButton.setEnabled(building != null);
    }

    private void upgradeSelectedBuilding() {
        if (selectedRow >= 0 && selectedCol >= 0) {
            Building building = gameEngine.getBuilding(selectedRow, selectedCol);
            if (building != null && building.canUpgrade()) {
                int result = JOptionPane.showConfirmDialog(this,
                    "确定要升级这个建筑吗？\n升级费用: " + building.getUpgradeCost(),
                    "确认升级",
                    JOptionPane.YES_NO_OPTION);
                
                if (result == JOptionPane.YES_OPTION) {
                    if (gameEngine.upgradeBuilding(selectedRow, selectedCol)) {
                        updateDisplay();
                    } else {
                        JOptionPane.showMessageDialog(this, "升级失败！资金不足。", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        }
    }

    private void demolishSelectedBuilding() {
        if (selectedRow >= 0 && selectedCol >= 0) {
            Building building = gameEngine.getBuilding(selectedRow, selectedCol);
            if (building != null) {
                int refund = (int) (building.getBuildCost() * 0.5);
                int result = JOptionPane.showConfirmDialog(this,
                    "确定要拆除这个建筑吗？\n将获得退款: " + refund,
                    "确认拆除",
                    JOptionPane.YES_NO_OPTION);
                
                if (result == JOptionPane.YES_OPTION) {
                    if (gameEngine.demolishBuilding(selectedRow, selectedCol)) {
                        selectedRow = -1;
                        selectedCol = -1;
                        upgradeButton.setEnabled(false);
                        demolishButton.setEnabled(false);
                        if (cityMapPanel != null) {
                            cityMapPanel.clearSelection();
                        }
                        updateDisplay();
                    }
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
        turnLabel.setText("📅 回合: " + gameEngine.getTurn());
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
        
        incomeLabel.setText("📈 每回合收入: " + resources.getIncomePerTurn());

        updatePeopleLabel();
        updateEventLog();
        
        if (cityMapPanel != null) {
            cityMapPanel.repaint();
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
            • 选择左侧建筑按钮，然后点击地图上的空地建造
            • 点击已有建筑可以查看详情，进行升级或拆除
            • 点击"下一回合"结算收入并进入下一回合
            • 观察街道上的行人，他们会进出建筑

            🏠 住宅：
            • 造价：100金币
            • 每级人口：+10
            • 每级耗电：+5
            • 效果：增加城市人口，行人会从住宅出来

            🏪 商店：
            • 造价：200金币
            • 每级收入：+15/回合
            • 每级耗电：+10
            • 效果：每回合产生收入，行人会进入商店

            ⚡ 发电站：
            • 造价：500金币
            • 每级发电：+50
            • 效果：为城市提供电力

            🚶 行人系统：
            • 建造住宅后会出现行人
            • 行人会在街道上行走
            • 行人会进入商店和住宅
            • 人口越多，行人越多

            ⚠️ 注意事项：
            • 电力不足时无法建造新建筑（发电站除外）
            • 升级费用每次增加50%
            • 拆除建筑获得50%退款
            • 保持电力充足，城市才能正常运转
            """;
        
        JTextArea helpArea = new JTextArea(helpText);
        helpArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        helpArea.setEditable(false);
        helpArea.setLineWrap(true);
        helpArea.setWrapStyleWord(true);
        helpArea.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(helpArea);
        scrollPane.setPreferredSize(new Dimension(450, 500));
        
        JOptionPane.showMessageDialog(this, scrollPane, "游戏帮助", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void dispose() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
        super.dispose();
    }
}
