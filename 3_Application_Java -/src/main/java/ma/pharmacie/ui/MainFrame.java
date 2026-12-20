package ma.pharmacie.ui;

import ma.pharmacie.model.Utilisateur;
import ma.pharmacie.ui.panels.ApprovisionnementPanel;
import ma.pharmacie.ui.panels.ClientPanel;
import ma.pharmacie.ui.panels.DashboardPanel;
import ma.pharmacie.ui.panels.FournisseurPanel;
import ma.pharmacie.ui.panels.MedicamentPanel;
import ma.pharmacie.ui.panels.VentePanel;
import ma.pharmacie.ui.theme.AppTheme;
import ma.pharmacie.ui.theme.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final Utilisateur currentUser;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel pageTitleLabel = new JLabel("Tableau de bord");
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final DashboardPanel dashboardPanel;
    private final MedicamentPanel medicamentPanel;
    private final VentePanel ventePanel;
    private final ApprovisionnementPanel approPanel;
    private final ClientPanel clientPanel;
    private final FournisseurPanel fournisseurPanel;

    public MainFrame(Utilisateur user) {
        this.currentUser = user;

        setTitle("Pharmacie Toubkal - Gestion de Pharmacie");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1080, 660));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());

        // ================= 1. SIDEBAR GAUCHE =================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(AppTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(22, 16, 20, 16));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);
        brandBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        brandBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel miniCross = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.PRIMARY);
                g2.fillRoundRect(0, 0, 34, 34, 10, 10);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(13, 7, 8, 20, 3, 3);
                g2.fillRoundRect(7, 13, 20, 8, 3, 3);
                g2.dispose();
            }
        };
        miniCross.setOpaque(false);
        miniCross.setPreferredSize(new Dimension(34, 34));

        JLabel logoTxt = new JLabel("Pharmacie Toubkal");
        logoTxt.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logoTxt.setForeground(Color.WHITE);

        brandBox.add(miniCross);
        brandBox.add(logoTxt);

        sidebar.add(brandBox);
        sidebar.add(Box.createVerticalStrut(28));

        addNavButton(sidebar, "DASHBOARD", "Tableau de bord");
        addNavButton(sidebar, "MEDICAMENTS", "Médicaments & Stock");
        addNavButton(sidebar, "VENTES", "Ventes (Caisse)");
        addNavButton(sidebar, "APPROS", "Approvisionnements");
        addNavButton(sidebar, "CLIENTS", "Clients");
        addNavButton(sidebar, "FOURNISSEURS", "Fournisseurs");

        sidebar.add(Box.createVerticalGlue());

        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.SIDEBAR_HOVER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(14));

        JLabel userLabel = new JLabel(currentUser.getNomComplet());
        userLabel.setFont(AppTheme.FONT_BOLD);
        userLabel.setForeground(Color.WHITE);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleLabel = new JLabel("Rôle : " + currentUser.getRole());
        roleLabel.setFont(AppTheme.FONT_SMALL);
        roleLabel.setForeground(new Color(148, 163, 184));
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton logoutBtn = UIUtils.createButton("Déconnexion", AppTheme.DANGER);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Voulez-vous vraiment vous déconnecter ?",
                    "Déconnexion", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            }
        });

        sidebar.add(userLabel);
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(roleLabel);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(logoutBtn);

        // ================= 2. TOP BAR + CONTENU CENTRAL =================
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(AppTheme.BG_MAIN);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(0, 64));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER_COLOR),
                new EmptyBorder(0, 24, 0, 24)
        ));

        pageTitleLabel.setFont(AppTheme.FONT_TITLE);
        pageTitleLabel.setForeground(AppTheme.TEXT_DARK);

        JLabel badgeUser = new JLabel("Connecté : " + currentUser.getNomComplet() + " (" + currentUser.getRole() + ")");
        badgeUser.setFont(AppTheme.FONT_SMALL);
        badgeUser.setForeground(AppTheme.PRIMARY_DARK);
        badgeUser.setOpaque(true);
        badgeUser.setBackground(AppTheme.PRIMARY_LIGHT);
        badgeUser.setBorder(new EmptyBorder(6, 12, 6, 12));

        JPanel badgeWrapper = new JPanel(new GridBagLayout());
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(badgeUser);

        topBar.add(pageTitleLabel, BorderLayout.WEST);
        topBar.add(badgeWrapper, BorderLayout.EAST);

        // Tous les 6 modules actifs
        dashboardPanel = new DashboardPanel();
        medicamentPanel = new MedicamentPanel();
        ventePanel = new VentePanel(currentUser);
        approPanel = new ApprovisionnementPanel(currentUser);
        clientPanel = new ClientPanel();
        fournisseurPanel = new FournisseurPanel();

        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(medicamentPanel, "MEDICAMENTS");
        contentPanel.add(ventePanel, "VENTES");
        contentPanel.add(approPanel, "APPROS");
        contentPanel.add(clientPanel, "CLIENTS");
        contentPanel.add(fournisseurPanel, "FOURNISSEURS");

        rightContainer.add(topBar, BorderLayout.NORTH);
        rightContainer.add(contentPanel, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(rightContainer, BorderLayout.CENTER);
        setContentPane(root);

        switchPanel("DASHBOARD", "Tableau de bord");
    }

    private void addNavButton(JPanel sidebar, String key, String label) {
        JButton btn = new JButton(label);
        btn.setFont(AppTheme.FONT_BOLD);
        btn.setForeground(new Color(203, 213, 225));
        btn.setBackground(AppTheme.SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(11, 16, 11, 16));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addActionListener(e -> switchPanel(key, label));

        navButtons.put(key, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private void switchPanel(String key, String title) {
        cardLayout.show(contentPanel, key);
        pageTitleLabel.setText(title);

        switch (key) {
            case "DASHBOARD" -> dashboardPanel.loadData();
            case "MEDICAMENTS" -> {
                medicamentPanel.loadCategories();
                medicamentPanel.loadData();
            }
            case "VENTES" -> ventePanel.loadData();
            case "APPROS" -> approPanel.loadData();
            case "CLIENTS" -> clientPanel.loadData();
            case "FOURNISSEURS" -> fournisseurPanel.loadData();
        }

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            boolean active = entry.getKey().equals(key);
            btn.setBackground(active ? AppTheme.PRIMARY : AppTheme.SIDEBAR_BG);
            btn.setForeground(active ? Color.WHITE : new Color(203, 213, 225));
        }
    }
}