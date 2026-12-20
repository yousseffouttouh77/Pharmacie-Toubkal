package ma.pharmacie.ui;

import ma.pharmacie.dao.UtilisateurDAO;
import ma.pharmacie.model.Utilisateur;
import ma.pharmacie.ui.theme.AppTheme;
import ma.pharmacie.ui.theme.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final JTextField loginField;
    private final JPasswordField passwordField;
    private final JLabel errorLabel;
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public LoginFrame() {
        setTitle("Pharmacie Toubkal - Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 520);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));

        // ================= PANNEAU GAUCHE (BRANDING PHARMACIE) =================
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Dégradé vert émeraude moderne
                GradientPaint gp = new GradientPaint(0, 0, AppTheme.PRIMARY, getWidth(), getHeight(), AppTheme.SIDEBAR_BG);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Cercles décoratifs translucides
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(-60, -60, 220, 220);
                g2.fillOval(getWidth() - 140, getHeight() - 140, 240, 240);
                g2.dispose();
            }
        };
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(75, 45, 50, 45));

        // Logo croix de pharmacie vectoriel
        JPanel logoCross = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 35));
                g2.fillRoundRect(0, 0, 74, 74, 20, 20);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(29, 15, 16, 44, 6, 6);
                g2.fillRoundRect(15, 29, 44, 16, 6, 6);
                g2.dispose();
            }
        };
        logoCross.setOpaque(false);
        logoCross.setMaximumSize(new Dimension(74, 74));
        logoCross.setPreferredSize(new Dimension(74, 74));
        logoCross.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brandTitle = new JLabel("Pharmacie Toubkal");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brandSub = new JLabel("<html>Système de gestion moderne<br>des stocks, ventes et approvisionnements.</html>");
        brandSub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        brandSub.setForeground(new Color(204, 251, 241));
        brandSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel footerNote = new JLabel("Java Swing • JDBC • MySQL");
        footerNote.setFont(AppTheme.FONT_SMALL);
        footerNote.setForeground(new Color(148, 163, 184));
        footerNote.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftPanel.add(logoCross);
        leftPanel.add(Box.createVerticalStrut(24));
        leftPanel.add(brandTitle);
        leftPanel.add(Box.createVerticalStrut(12));
        leftPanel.add(brandSub);
        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(footerNote);

        // ================= PANNEAU DROIT (FORMULAIRE) =================
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);

        JPanel formBox = new JPanel();
        formBox.setOpaque(false);
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setPreferredSize(new Dimension(320, 360));

        JLabel welcomeLabel = new JLabel("Bienvenue");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcomeLabel.setForeground(AppTheme.TEXT_DARK);
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Connectez-vous à votre espace pharmacie");
        subtitleLabel.setFont(AppTheme.FONT_REGULAR);
        subtitleLabel.setForeground(AppTheme.TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLbl = new JLabel("Identifiant (Login)");
        userLbl.setFont(AppTheme.FONT_BOLD);
        userLbl.setForeground(AppTheme.TEXT_DARK);
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginField = UIUtils.createTextField("Ex: admin ou pharma");
        loginField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLbl = new JLabel("Mot de passe");
        passLbl.setFont(AppTheme.FONT_BOLD);
        passLbl.setForeground(AppTheme.TEXT_DARK);
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = UIUtils.createPasswordField("Entrez votre mot de passe");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(AppTheme.FONT_SMALL);
        errorLabel.setForeground(AppTheme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginBtn = UIUtils.createButton("Se connecter", AppTheme.PRIMARY);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginBtn.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(loginBtn);

        JLabel hintLabel = new JLabel("Utilisez votre compte de pharmacie.");
        hintLabel.setFont(AppTheme.FONT_SMALL);
        hintLabel.setForeground(AppTheme.TEXT_MUTED);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formBox.add(welcomeLabel);
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(subtitleLabel);
        formBox.add(Box.createVerticalStrut(28));
        formBox.add(userLbl);
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(loginField);
        formBox.add(Box.createVerticalStrut(16));
        formBox.add(passLbl);
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(passwordField);
        formBox.add(Box.createVerticalStrut(10));
        formBox.add(errorLabel);
        formBox.add(Box.createVerticalStrut(10));
        formBox.add(loginBtn);
        formBox.add(Box.createVerticalStrut(18));
        formBox.add(hintLabel);

        rightPanel.add(formBox);

        root.add(leftPanel);
        root.add(rightPanel);
        setContentPane(root);
    }

    private void handleLogin() {
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (login.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Veuillez remplir l'identifiant et le mot de passe.");
            return;
        }

        try {
            Utilisateur user = utilisateurDAO.authentifier(login, password);
            if (user != null) {
                dispose();
                SwingUtilities.invokeLater(() -> new MainFrame(user).setVisible(true));
            } else {
                errorLabel.setText("Identifiant ou mot de passe incorrect (ou compte inactif).");
                passwordField.setText("");
            }
        } catch (Exception ex) {
            errorLabel.setText("Erreur de connexion à la base de données.");
            JOptionPane.showMessageDialog(this,
                    "Impossible de contacter MySQL :\n" + ex.getMessage(),
                    "Erreur Base de Données", JOptionPane.ERROR_MESSAGE);
        }
    }
}
