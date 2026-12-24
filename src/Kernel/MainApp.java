package Kernel;

import GUI.MainWindow;

import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainWindow::new);
    }
}
