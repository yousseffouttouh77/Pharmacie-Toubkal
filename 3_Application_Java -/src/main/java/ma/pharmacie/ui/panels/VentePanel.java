package ma.pharmacie.ui.panels;

import ma.pharmacie.dao.ClientDAO;
import ma.pharmacie.dao.MedicamentDAO;
import ma.pharmacie.dao.VenteDAO;
import ma.pharmacie.model.Client;
import ma.pharmacie.model.LigneVente;
import ma.pharmacie.model.Medicament;
import ma.pharmacie.model.Utilisateur;
import ma.pharmacie.ui.theme.AppTheme;
import ma.pharmacie.ui.theme.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VentePanel extends JPanel {

    private final Utilisateur currentUser;
    private final MedicamentDAO medicamentDAO = new MedicamentDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final VenteDAO venteDAO = new VenteDAO();

    private final JComboBox<Client> clientCombo = new JComboBox<>();
    private final JComboBox<String> paiementCombo = new JComboBox<>(new String[]{"Espèces", "Carte bancaire", "Chèque"});
    private final JComboBox<Medicament> medicamentCombo = new JComboBox<>();
    private final JSpinner quantiteSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));

    private final List<LigneVente> panier = new ArrayList<>();
    private final DefaultTableModel panierModel;
    private final JTable panierTable;
    private final JLabel totalLabel = new JLabel("0.00 DH");

    private final DefaultTableModel historiqueModel;

    public VentePanel(Utilisateur currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(18, 24, 24, 24));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppTheme.FONT_BOLD);

        // ================= ONGLET 1 : CAISSE / NOUVELLE VENTE =================
        JPanel caisseTab = new JPanel(new BorderLayout(18, 0));
        caisseTab.setBackground(AppTheme.BG_MAIN);
        caisseTab.setBorder(new EmptyBorder(14, 0, 0, 0));

        // Panneau gauche : Panier en cours
        JPanel panierCard = UIUtils.createCardPanel(new BorderLayout(0, 14));
        JLabel panierTitle = new JLabel("Panier de la vente en cours");
        panierTitle.setFont(AppTheme.FONT_SUBTITLE);
        panierTitle.setForeground(AppTheme.TEXT_DARK);

        panierModel = new DefaultTableModel(
                new String[]{"Médicament", "Prix Unitaire (DH)", "Quantité", "Sous-total (DH)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        panierTable = new JTable(panierModel);
        UIUtils.styleTable(panierTable);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        panierTable.getColumnModel().getColumn(1).setCellRenderer(center);
        panierTable.getColumnModel().getColumn(2).setCellRenderer(center);

        DefaultTableCellRenderer rightBold = new DefaultTableCellRenderer();
        rightBold.setHorizontalAlignment(SwingConstants.RIGHT);
        rightBold.setFont(AppTheme.FONT_BOLD);
        rightBold.setForeground(AppTheme.PRIMARY_DARK);
        panierTable.getColumnModel().getColumn(3).setCellRenderer(rightBold);

        // Bas du panier : boutons retirer/vider + Total
        JPanel panierFooter = new JPanel(new BorderLayout(12, 0));
        panierFooter.setOpaque(false);

        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftBtns.setOpaque(false);
        JButton removeBtn = UIUtils.createButton("Retirer la ligne", AppTheme.DANGER);
        JButton clearBtn = UIUtils.createSecondaryButton("Vider le panier");
        removeBtn.addActionListener(e -> removeSelectedLine());
        clearBtn.addActionListener(e -> clearPanier());
        leftBtns.add(removeBtn);
        leftBtns.add(clearBtn);

        JPanel totalBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        totalBox.setOpaque(false);
        JLabel totalTxt = new JLabel("TOTAL À PAYER :");
        totalTxt.setFont(AppTheme.FONT_SUBTITLE);
        totalTxt.setForeground(AppTheme.TEXT_MUTED);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        totalLabel.setForeground(AppTheme.PRIMARY);
        totalBox.add(totalTxt);
        totalBox.add(totalLabel);

        panierFooter.add(leftBtns, BorderLayout.WEST);
        panierFooter.add(totalBox, BorderLayout.EAST);

        panierCard.add(panierTitle, BorderLayout.NORTH);
        panierCard.add(new JScrollPane(panierTable), BorderLayout.CENTER);
        panierCard.add(panierFooter, BorderLayout.SOUTH);

        // Panneau droit : Sélection client, médicament et validation
        JPanel formCard = UIUtils.createCardPanel(new BorderLayout(0, 16));
        formCard.setPreferredSize(new Dimension(350, 0));

        JLabel formTitle = new JLabel("Nouvelle Vente");
        formTitle.setFont(AppTheme.FONT_SUBTITLE);
        formTitle.setForeground(AppTheme.PRIMARY);

        JPanel formFields = new JPanel();
        formFields.setOpaque(false);
        formFields.setLayout(new BoxLayout(formFields, BoxLayout.Y_AXIS));

        styleCombo(clientCombo);
        styleCombo(paiementCombo);
        styleCombo(medicamentCombo);
        quantiteSpinner.setFont(AppTheme.FONT_REGULAR);
        quantiteSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        quantiteSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);

        addLabel(formFields, "Client (optionnel)");
        formFields.add(clientCombo);
        formFields.add(Box.createVerticalStrut(12));

        addLabel(formFields, "Mode de paiement");
        formFields.add(paiementCombo);
        formFields.add(Box.createVerticalStrut(18));

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        formFields.add(sep);
        formFields.add(Box.createVerticalStrut(14));

        addLabel(formFields, "Médicament à vendre");
        formFields.add(medicamentCombo);
        formFields.add(Box.createVerticalStrut(12));

        addLabel(formFields, "Quantité");
        formFields.add(quantiteSpinner);
        formFields.add(Box.createVerticalStrut(16));

        JButton addCartBtn = UIUtils.createButton("+ Ajouter au panier", AppTheme.INFO);
        addCartBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        addCartBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addCartBtn.addActionListener(e -> addToPanier());
        formFields.add(addCartBtn);

        JButton validateBtn = UIUtils.createButton("Valider la vente", AppTheme.PRIMARY);
        validateBtn.setPreferredSize(new Dimension(0, 46));
        validateBtn.addActionListener(e -> handleValidateVente());

        formCard.add(formTitle, BorderLayout.NORTH);
        formCard.add(formFields, BorderLayout.CENTER);
        formCard.add(validateBtn, BorderLayout.SOUTH);

        caisseTab.add(panierCard, BorderLayout.CENTER);
        caisseTab.add(formCard, BorderLayout.EAST);

        // ================= ONGLET 2 : HISTORIQUE DES VENTES =================
        JPanel histTab = UIUtils.createCardPanel(new BorderLayout(0, 12));
        histTab.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel histHeader = new JPanel(new BorderLayout());
        histHeader.setOpaque(false);
        JLabel histTitle = new JLabel("Historique complet des ventes");
        histTitle.setFont(AppTheme.FONT_SUBTITLE);
        JButton refreshBtn = UIUtils.createSecondaryButton("Actualiser");
        refreshBtn.addActionListener(e -> loadHistorique());
        histHeader.add(histTitle, BorderLayout.WEST);
        JButton details = UIUtils.createButton("Voir les détails", AppTheme.PRIMARY);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(details);
        actions.add(refreshBtn);
        histHeader.add(actions, BorderLayout.EAST);

        historiqueModel = new DefaultTableModel(
                new String[]{"N° Vente", "Date", "Client", "Caissier", "Paiement", "Articles", "Montant Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable histTable = new JTable(historiqueModel);
        UIUtils.styleTable(histTable);
        histTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        details.setEnabled(false);
        histTable.getSelectionModel().addListSelectionListener(e ->
                details.setEnabled(histTable.getSelectedRow() >= 0));
        details.addActionListener(e -> afficherDetails(histTable));
        histTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)
                        && histTable.rowAtPoint(e.getPoint()) >= 0) afficherDetails(histTable);
            }
        });
        histTable.getColumnModel().getColumn(5).setCellRenderer(center);
        histTable.getColumnModel().getColumn(6).setCellRenderer(rightBold);

        histTab.add(histHeader, BorderLayout.NORTH);
        histTab.add(new JScrollPane(histTable), BorderLayout.CENTER);

        tabs.addTab("Nouvelle Vente (Caisse)", caisseTab);
        tabs.addTab("Historique des Ventes", histTab);

        add(tabs, BorderLayout.CENTER);
        loadData();
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setFont(AppTheme.FONT_REGULAR);
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void addLabel(JPanel parent, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppTheme.FONT_SMALL);
        lbl.setForeground(AppTheme.TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));
    }

    public void loadData() {
        try {
            clientCombo.removeAllItems();
            clientCombo.addItem(new Client(0, "de passage", "Client", "", "", null));
            for (Client c : clientDAO.findAll("")) {
                clientCombo.addItem(c);
            }

            medicamentCombo.removeAllItems();
            for (Medicament m : medicamentDAO.findAll("", false)) {
                medicamentCombo.addItem(m);
            }

            loadHistorique();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur chargement données ventes : " + e.getMessage(),
                    "Erreur SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void afficherDetails(JTable table) {
        if (table.getSelectedRow() < 0) return;
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        String ref = historiqueModel.getValueAt(row, 0).toString();
        try {
            var lignes = venteDAO.getDetails(Integer.parseInt(ref.replace("#", "")));
            if (lignes.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Aucune ligne pour la vente " + ref);
                return;
            }
            var model = new DefaultTableModel(new String[]{"Médicament", "Quantité", "Prix unitaire (DH)", "Montant (DH)"}, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            var total = java.math.BigDecimal.ZERO;
            for (var d : lignes) {
                model.addRow(new Object[]{d.nom(), d.quantite(), d.prix(), d.montant()});
                total = total.add(d.montant());
            }
            JTable produits = new JTable(model);
            UIUtils.styleTable(produits);
            produits.getColumnModel().getColumn(0).setPreferredWidth(215);
            produits.setPreferredScrollableViewportSize(new Dimension(650, 200));
            JPanel vue = new JPanel(new BorderLayout(0, 12));
            vue.add(new JLabel(historiqueModel.getValueAt(row, 1) + "   •   Client : " +
                    historiqueModel.getValueAt(row, 2) + "   •   " + historiqueModel.getValueAt(row, 4)), BorderLayout.NORTH);
            vue.add(new JScrollPane(produits), BorderLayout.CENTER);
            vue.add(new JLabel("Total : " + total.toPlainString() + " DH", SwingConstants.RIGHT), BorderLayout.SOUTH);
            JOptionPane.showMessageDialog(this, vue, "Détail de la vente " + ref, JOptionPane.PLAIN_MESSAGE);
        } catch (java.sql.SQLException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lecture de la vente impossible", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadHistorique() {
        try {
            historiqueModel.setRowCount(0);
            for (Object[] row : venteDAO.getHistoriqueVentes()) {
                historiqueModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur historique ventes : " + e.getMessage(),
                    "Erreur SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addToPanier() {
        Medicament med = (Medicament) medicamentCombo.getSelectedItem();
        if (med == null) return;

        int qte = (Integer) quantiteSpinner.getValue();
        if (med.getQuantiteStock() <= 0) {
            JOptionPane.showMessageDialog(this, "Ce médicament est en rupture de stock !",
                    "Stock épuisé", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Vérifier si le médicament est déjà dans le panier
        for (LigneVente l : panier) {
            if (l.getIdMedicament() == med.getIdMedicament()) {
                int nouvelleQte = l.getQuantite() + qte;
                if (nouvelleQte > med.getQuantiteStock()) {
                    JOptionPane.showMessageDialog(this,
                            "Stock insuffisant ! Stock disponible : " + med.getQuantiteStock(),
                            "Stock insuffisant", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                l.setQuantite(nouvelleQte);
                refreshPanierTable();
                quantiteSpinner.setValue(1);
                return;
            }
        }

        if (qte > med.getQuantiteStock()) {
            JOptionPane.showMessageDialog(this,
                    "Stock insuffisant ! Stock disponible : " + med.getQuantiteStock(),
                    "Stock insuffisant", JOptionPane.WARNING_MESSAGE);
            return;
        }

        panier.add(new LigneVente(med.getIdMedicament(), med.getNomMedicament(), qte, med.getPrixUnitaire()));
        refreshPanierTable();
        quantiteSpinner.setValue(1);
    }

    private void removeSelectedLine() {
        int row = panierTable.getSelectedRow();
        if (row >= 0) {
            panier.remove(row);
            refreshPanierTable();
        }
    }

    private void clearPanier() {
        panier.clear();
        refreshPanierTable();
    }

    private void refreshPanierTable() {
        panierModel.setRowCount(0);
        double total = 0;
        for (LigneVente l : panier) {
            total += l.getSousTotal();
            panierModel.addRow(new Object[]{
                    l.getNomMedicament(),
                    String.format("%.2f", l.getPrixUnitaire()),
                    l.getQuantite(),
                    String.format("%.2f", l.getSousTotal())
            });
        }
        totalLabel.setText(String.format("%.2f DH", total));
    }

    private void handleValidateVente() {
        if (panier.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ajoutez au moins un médicament au panier avant de valider.",
                    "Panier vide", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Client selectedClient = (Client) clientCombo.getSelectedItem();
        Integer idClient = (selectedClient != null && selectedClient.getIdClient() > 0)
                ? selectedClient.getIdClient() : null;
        String clientName = (selectedClient != null) ? selectedClient.toString() : "Client de passage";
        String modePaiement = (String) paiementCombo.getSelectedItem();

        try {
            List<LigneVente> lignesCopy = new ArrayList<>(panier);
            int idVente = venteDAO.enregistrerVente(currentUser.getIdUtilisateur(), idClient, modePaiement, lignesCopy);
            showReceiptDialog(idVente, clientName, modePaiement, lignesCopy);
            clearPanier();
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Échec de l'enregistrement de la vente :\n" + ex.getMessage(),
                    "Erreur Vente", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showReceiptDialog(int idVente, String clientName, String modePaiement, List<LigneVente> lignes) {
        StringBuilder sb = new StringBuilder();
        double total = 0;
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        sb.append("========================================\n");
        sb.append("           PHARMACIE TOUBKAL            \n");
        sb.append("========================================\n");
        sb.append("Ticket N° : #").append(idVente).append("\n");
        sb.append("Date      : ").append(now).append("\n");
        sb.append("Caissier  : ").append(currentUser.getNomComplet()).append("\n");
        sb.append("Client    : ").append(clientName).append("\n");
        sb.append("Paiement  : ").append(modePaiement).append("\n");
        sb.append("----------------------------------------\n");
        for (LigneVente l : lignes) {
            total += l.getSousTotal();
            sb.append(String.format("%-22s x%-3d %8.2f DH\n",
                    l.getNomMedicament().length() > 22 ? l.getNomMedicament().substring(0, 22) : l.getNomMedicament(),
                    l.getQuantite(),
                    l.getSousTotal()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL PAYÉ : %22.2f DH\n", total));
        sb.append("========================================\n");
        sb.append("     Merci de votre visite & santé !    \n");

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setMargin(new Insets(12, 14, 12, 14));

        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Vente enregistrée — Reçu #" + idVente, JOptionPane.INFORMATION_MESSAGE);
    }
}