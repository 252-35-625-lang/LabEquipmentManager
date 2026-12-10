package main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.EquipmentManagerGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing Look and Feel
            }
            new EquipmentManagerGUI();
        });
    }
}