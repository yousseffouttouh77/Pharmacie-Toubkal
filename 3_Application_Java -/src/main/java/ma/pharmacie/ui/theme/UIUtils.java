package ma.pharmacie.ui.theme;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UIUtils {

    // Carte blanche avec coins arrondis et bordure fine
    public static JPanel createCardPanel(LayoutManager layout) {
        JPanel card = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(AppTheme.BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        return card;
    }

    // Bouton principal coloré
    public static JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(AppTheme.FONT_BOLD);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 24, 38));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0;");
        return btn;
    }

    // Bouton secondaire (gris clair / neutre)
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(AppTheme.FONT_BOLD);
        btn.setBackground(new Color(226, 232, 240));
        btn.setForeground(AppTheme.TEXT_DARK);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, 38));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0;");
        return btn;
    }

    // Champ texte avec placeholder intégré
    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(AppTheme.FONT_REGULAR);
        field.setPreferredSize(new Dimension(220, 38));
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        return field;
    }

    // Champ mot de passe avec bouton "Afficher/Masquer" intégré par FlatLaf
    public static JPasswordField createPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField();
        field.setFont(AppTheme.FONT_REGULAR);
        field.setPreferredSize(new Dimension(220, 38));
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true;");
        return field;
    }

    // Style moderne pour les JTable
    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(AppTheme.FONT_REGULAR);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(AppTheme.BORDER_COLOR);
        table.setShowVerticalLines(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setForeground(AppTheme.TEXT_DARK);
        table.setFillsViewportHeight(true);
    }

    // Carte KPI moderne pour le Tableau de bord (avec barre de couleur à gauche)
    public static JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = createCardPanel(new BorderLayout(12, 6));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accentColor);
        accentBar.setPreferredSize(new Dimension(5, 0));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(AppTheme.FONT_SMALL);
        titleLabel.setForeground(AppTheme.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(AppTheme.TEXT_DARK);

        content.add(titleLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(valueLabel);

        card.add(accentBar, BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);
        return card;
    }
}