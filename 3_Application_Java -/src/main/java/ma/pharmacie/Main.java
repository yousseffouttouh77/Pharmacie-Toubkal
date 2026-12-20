package ma.pharmacie;

import ma.pharmacie.ui.LoginFrame;
import ma.pharmacie.ui.theme.AppTheme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AppTheme.setup();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}