package com.citybuilder;

import com.citybuilder.gui.CityBuilderGUI;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CityBuilderGUI gui = new CityBuilderGUI();
            gui.setVisible(true);
        });
    }
}
