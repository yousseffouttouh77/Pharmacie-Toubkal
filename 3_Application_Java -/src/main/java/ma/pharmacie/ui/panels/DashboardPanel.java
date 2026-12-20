package ma.pharmacie.ui.panels;

import ma.pharmacie.dao.DashboardDAO;
import ma.pharmacie.ui.theme.AppTheme;
import ma.pharmacie.ui.theme.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    private final JLabel lblClients = new JLabel("0");
    private final JLabel lblFournisseurs = new JLabel("0");
    private final JLabel lblTotalMeds = new JLabel("0");
    private final JLabel lblAlertes = new JLabel("0");
    private final JLabel lblTotalVentes = new JLabel("0");
    private final JLabel lblChiffreAffaires = new JLabel("0.00 DH");

    private final DefaultTableModel alertesModel;
    private final DefaultTableModel ventesModel;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // ================= LIGNE DU HAUT : TITRE + ACTUALISER =================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel subTitle = new JLabel("Vue d'ensemble en temps réel de votre pharmacie");
        subTitle.setFont(AppTheme.FONT_REGULAR);
        subTitle.setForeground(AppTheme.TEXT_MUTED);

        JButton refreshBtn = UIUtils.createSecondaryButton("Actualiser");
        refreshBtn.addActionListener(e -> loadData());

        headerPanel.add(subTitle, BorderLayout.WEST);
        headerPanel.add(refreshBtn, BorderLayout.EAST);

        // ================= 6 CARTES KPI =================
        JPanel kpiGrid = new JPanel(new GridLayout(2, 3, 12, 10));
        kpiGrid.setOpaque(false);
        kpiGrid.setPreferredSize(new Dimension(0, 202));

        kpiGrid.add(UIUtils.createKpiCard("TOTAL MÉDICAMENTS", lblTotalMeds, AppTheme.PRIMARY));
        kpiGrid.add(UIUtils.createKpiCard("CLIENTS", lblClients, AppTheme.INFO));
        kpiGrid.add(UIUtils.createKpiCard("FOURNISSEURS", lblFournisseurs, AppTheme.PRIMARY));
        kpiGrid.add(UIUtils.createKpiCard("ALERTES STOCK FAIBLE", lblAlertes, AppTheme.DANGER));
        kpiGrid.add(UIUtils.createKpiCard("NOMBRE DE VENTES", lblTotalVentes, AppTheme.INFO));
        kpiGrid.add(UIUtils.createKpiCard("CHIFFRE D'AFFAIRES", lblChiffreAffaires, AppTheme.SUCCESS));

        JPanel topWrapper = new JPanel(new BorderLayout(0, 16));
        topWrapper.setOpaque(false);
        topWrapper.add(headerPanel, BorderLayout.NORTH);
        topWrapper.add(kpiGrid, BorderLayout.CENTER);

        // ================= 2 TABLEAUX CÔTE À CÔTE =================
        JPanel tablesGrid = new JPanel(new GridLayout(1, 2, 18, 0));
        tablesGrid.setOpaque(false);

        // Table 1 : Alertes de stock faible
        alertesModel = new DefaultTableModel(
                new String[]{"Médicament", "Catégorie", "Stock", "Seuil", "Expiration"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable alertesTable = new JTable(alertesModel);
        UIUtils.styleTable(alertesTable);

        // Mettre la colonne "Stock" en rouge gras pour attirer l'attention
        DefaultTableCellRenderer dangerRenderer = new DefaultTableCellRenderer();
        dangerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        dangerRenderer.setForeground(AppTheme.DANGER);
        dangerRenderer.setFont(AppTheme.FONT_BOLD);
        alertesTable.getColumnModel().getColumn(2).setCellRenderer(dangerRenderer);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        alertesTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JPanel alertesCard = UIUtils.createCardPanel(new BorderLayout(0, 12));
        JLabel alertesTitle = new JLabel("Alertes Stock Faible (Stock < Seuil)");
        alertesTitle.setFont(AppTheme.FONT_SUBTITLE);
        alertesTitle.setForeground(AppTheme.DANGER);
        alertesCard.add(alertesTitle, BorderLayout.NORTH);
        alertesCard.add(new JScrollPane(alertesTable), BorderLayout.CENTER);

        // Table 2 : Dernières ventes
        ventesModel = new DefaultTableModel(
                new String[]{"N°", "Date", "Client", "Paiement", "Montant"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable ventesTable = new JTable(ventesModel);
        UIUtils.styleTable(ventesTable);

        DefaultTableCellRenderer rightBold = new DefaultTableCellRenderer();
        rightBold.setHorizontalAlignment(SwingConstants.RIGHT);
        rightBold.setForeground(AppTheme.PRIMARY_DARK);
        rightBold.setFont(AppTheme.FONT_BOLD);
        ventesTable.getColumnModel().getColumn(4).setCellRenderer(rightBold);

        JPanel ventesCard = UIUtils.createCardPanel(new BorderLayout(0, 12));
        JLabel ventesTitle = new JLabel("Dernières Ventes Enregistrées");
        ventesTitle.setFont(AppTheme.FONT_SUBTITLE);
        ventesTitle.setForeground(AppTheme.TEXT_DARK);
        ventesCard.add(ventesTitle, BorderLayout.NORTH);
        ventesCard.add(new JScrollPane(ventesTable), BorderLayout.CENTER);

        tablesGrid.add(alertesCard);
        tablesGrid.add(ventesCard);

        add(topWrapper, BorderLayout.NORTH);
        add(tablesGrid, BorderLayout.CENTER);

        loadData();
    }

    public void loadData() {
        try {
            DashboardDAO.DashboardStats stats = dashboardDAO.getStats();
            lblClients.setText(String.valueOf(stats.totalClients));
            lblFournisseurs.setText(String.valueOf(stats.totalFournisseurs));
            lblTotalMeds.setText(String.valueOf(stats.totalMedicaments));
            lblAlertes.setText(String.valueOf(stats.alertesStockFaible));
            lblTotalVentes.setText(String.valueOf(stats.totalVentes));
            lblChiffreAffaires.setText(String.format("%.2f DH", stats.chiffreAffaires));

            alertesModel.setRowCount(0);
            List<Object[]> alertes = dashboardDAO.getMedicamentsStockFaible();
            for (Object[] row : alertes) {
                alertesModel.addRow(row);
            }

            ventesModel.setRowCount(0);
            List<Object[]> ventes = dashboardDAO.getDernieresVentes();
            for (Object[] row : ventes) {
                ventesModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement du tableau de bord :\n" + e.getMessage(),
                    "Erreur SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
}