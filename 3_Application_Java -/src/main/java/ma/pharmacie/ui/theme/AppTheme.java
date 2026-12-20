package ma.pharmacie.ui.theme;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

public class AppTheme {

    // Palette Pharmacie Moderne
    public static final Color PRIMARY = new Color(15, 118, 110);       // Vert émeraude (#0F766E)
    public static final Color PRIMARY_DARK = new Color(17, 94, 89);    // Vert foncé (#115E59)
    public static final Color PRIMARY_LIGHT = new Color(204, 251, 241);// Vert très clair (#CCFBF1)

    public static final Color SIDEBAR_BG = new Color(15, 23, 42);      // Bleu nuit (#0F172A)
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);   // Survol sidebar (#1E293B)

    public static final Color BG_MAIN = new Color(241, 245, 249);      // Fond gris doux (#F1F5F9)
    public static final Color CARD_BG = Color.WHITE;                   // Fond des cartes
    public static final Color BORDER_COLOR = new Color(226, 232, 240); // Bordure fine (#E2E8F0)

    public static final Color TEXT_DARK = new Color(15, 23, 42);       // Texte principal
    public static final Color TEXT_MUTED = new Color(100, 116, 139);   // Texte secondaire

    public static final Color SUCCESS = new Color(22, 163, 74);        // Vert succès
    public static final Color WARNING = new Color(217, 119, 6);        // Orange alerte
    public static final Color DANGER = new Color(220, 38, 38);         // Rouge danger / suppression
    public static final Color INFO = new Color(37, 99, 235);           // Bleu info

    // Polices
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    // Appliquer FlatLaf + styles globaux une seule fois au démarrage
    public static void setup() {
        try {
            FlatLightLaf.setup();

            // Coins arrondis modernes partout
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ProgressBar.arc", 10);

            // Couleurs de focus et sélection
            UIManager.put("Component.focusColor", PRIMARY);
            UIManager.put("Component.focusedBorderColor", PRIMARY);
            UIManager.put("Button.default.background", PRIMARY);
            UIManager.put("Button.default.foreground", Color.WHITE);

            // Tableaux modernes
            UIManager.put("Table.rowHeight", 36);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
            UIManager.put("Table.selectionBackground", PRIMARY_LIGHT);
            UIManager.put("Table.selectionForeground", TEXT_DARK);
            UIManager.put("TableHeader.height", 40);
            UIManager.put("TableHeader.background", new Color(248, 250, 252));
            UIManager.put("TableHeader.font", FONT_BOLD);

            // Scrollbar fine
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.track", BG_MAIN);

            // Police par défaut
            UIManager.put("defaultFont", FONT_REGULAR);
        } catch (Exception e) {
            System.err.println("Impossible de charger FlatLaf : " + e.getMessage());
        }
    }
}