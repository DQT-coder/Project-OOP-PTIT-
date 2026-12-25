package ui;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow appWindow = new MainWindow();
            appWindow.showWindow();
        });
    }
}