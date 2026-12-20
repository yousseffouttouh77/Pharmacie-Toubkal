package ma.pharmacie.ui.panels;

import ma.pharmacie.dao.ApprovisionnementDAO;
import ma.pharmacie.dao.FournisseurDAO;
import ma.pharmacie.dao.MedicamentDAO;
import ma.pharmacie.model.Fournisseur;
import ma.pharmacie.model.LigneApprovisionnement;
import ma.pharmacie.model.Medicament;
import ma.pharmacie.model.Utilisateur;
import ma.pharmacie.ui.theme.AppTheme;
import ma.pharmacie.ui.theme.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ApprovisionnementPanel extends JPanel {

    private final Utilisateur currentUser;
    private final FournisseurDAO fournisseurDAO = new FournisseurDAO();
    private final MedicamentDAO medicamentDAO = new MedicamentDAO();
    private final ApprovisionnementDAO approDAO = new ApprovisionnementDAO();

    private final JComboBox<Fournisseur> fournisseurCombo = new JComboBox<>();
    private final JTextField refFactureField = UIUtils.createTextField("Ex: FAC-2026-003");
    private final JComboBox<Medicament> medicamentCombo = new JComboBox<>();
    private final JSpinner quantiteSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 10000, 5));
    private final JTextField prixAchatField = UIUtils.createTextField("Ex: 15.00");

    private final List<LigneApprovisionnement> lignes = new ArrayList<>();
    private final DefaultTableModel lignesModel;
    private final JTable lignesTable;
    private final JLabel totalLabel = new JLabel("0.00 DH");

    private final DefaultTableModel historiqueModel;

    public ApprovisionnementPanel(Utilisateur currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(18, 24, 24, 24));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppTheme.FONT_BOLD);

        // ================= ONGLET 1 : RÉCEPTION APPROVISIONNEMENT =================
        JPanel saisieTab = new JPanel(new BorderLayout(18, 0));
        saisieTab.setBackground(AppTheme.BG_MAIN);
        saisieTab.setBorder(new EmptyBorder(14, 0, 0, 0));

        // Gauche : Table des produits reçus
        JPanel listCard = UIUtils.createCardPanel(new BorderLayout(0, 14));
        JLabel listTitle = new JLabel("Médicaments réceptionnés (Stock augmenté automatiquement)");
        listTitle.setFont(AppTheme.FONT_SUBTITLE);
        listTitle.setForeground(AppTheme.TEXT_DARK);

        lignesModel = new DefaultTableModel(
                new String[]{"Médicament", "Prix d'achat (DH)", "Quantité reçue", "Sous-total (DH)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        lignesTable = new JTable(lignesModel);
        UIUtils.styleTable(lignesTable);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        lignesTable.getColumnModel().getColumn(1).setCellRenderer(center);
        lignesTable.getColumnModel().getColumn(2).setCellRenderer(center);

        DefaultTableCellRenderer rightBold = new DefaultTableCellRenderer();
        rightBold.setHorizontalAlignment(SwingConstants.RIGHT);
        rightBold.setFont(AppTheme.FONT_BOLD);
        rightBold.setForeground(AppTheme.PRIMARY_DARK);
        lignesTable.getColumnModel().getColumn(3).setCellRenderer(rightBold);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);

        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftBtns.setOpaque(false);
        JButton removeBtn = UIUtils.createButton("Retirer la ligne", AppTheme.DANGER);
        JButton clearBtn = UIUtils.createSecondaryButton("Vider");
        removeBtn.addActionListener(e -> {
            int row = lignesTable.getSelectedRow();
            if (row >= 0) {
                lignes.remove(row);
                refreshTable();
            }
        });
        clearBtn.addActionListener(e -> clearForm());
        leftBtns.add(removeBtn);
        leftBtns.add(clearBtn);

        JPanel totalBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        totalBox.setOpaque(false);
        JLabel totalTxt = new JLabel("TOTAL FACTURE :");
        totalTxt.setFont(AppTheme.FONT_SUBTITLE);
        totalTxt.setForeground(AppTheme.TEXT_MUTED);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        totalLabel.setForeground(AppTheme.PRIMARY);
        totalBox.add(totalTxt);
        totalBox.add(totalLabel);

        footer.add(leftBtns, BorderLayout.WEST);
        footer.add(totalBox, BorderLayout.EAST);

        listCard.add(listTitle, BorderLayout.NORTH);
        listCard.add(new JScrollPane(lignesTable), BorderLayout.CENTER);
        listCard.add(footer, BorderLayout.SOUTH);

        // Droite : Formulaire
        JPanel formCard = UIUtils.createCardPanel(new BorderLayout(0, 16));
        formCard.setPreferredSize(new Dimension(350, 0));

        JLabel formTitle = new JLabel("Nouvel Approvisionnement");
        formTitle.setFont(AppTheme.FONT_SUBTITLE);
        formTitle.setForeground(AppTheme.PRIMARY);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        styleCombo(fournisseurCombo);
        styleCombo(medicamentCombo);
        refFactureField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        refFactureField.setAlignmentX(Component.LEFT_ALIGNMENT);
        quantiteSpinner.setFont(AppTheme.FONT_REGULAR);
        quantiteSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        quantiteSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        prixAchatField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        prixAchatField.setAlignmentX(Component.LEFT_ALIGNMENT);

        addLabel(fields, "Fournisseur *");
        fields.add(fournisseurCombo);
        fields.add(Box.createVerticalStrut(12));

        addLabel(fields, "Référence facture *");
        fields.add(refFactureField);
        fields.add(Box.createVerticalStrut(16));

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        fields.add(sep);
        fields.add(Box.createVerticalStrut(14));

        addLabel(fields, "Médicament reçu");
        fields.add(medicamentCombo);
        fields.add(Box.createVerticalStrut(12));

        addLabel(fields, "Quantité reçue");
        fields.add(quantiteSpinner);
        fields.add(Box.createVerticalStrut(12));

        addLabel(fields, "Prix d'achat unitaire (DH)");
        fields.add(prixAchatField);
        fields.add(Box.createVerticalStrut(16));

        JButton addLineBtn = UIUtils.createButton("+ Ajouter à la réception", AppTheme.INFO);
        addLineBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        addLineBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addLineBtn.addActionListener(e -> addLine());
        fields.add(addLineBtn);

        JButton saveBtn = UIUtils.createButton("Enregistrer l'approvisionnement", AppTheme.PRIMARY);
        saveBtn.setPreferredSize(new Dimension(0, 46));
        saveBtn.addActionListener(e -> handleSaveAppro());

        formCard.add(formTitle, BorderLayout.NORTH);
        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(saveBtn, BorderLayout.SOUTH);

        saisieTab.add(listCard, BorderLayout.CENTER);
        saisieTab.add(formCard, BorderLayout.EAST);

        // ================= ONGLET 2 : HISTORIQUE =================
        JPanel histTab = UIUtils.createCardPanel(new BorderLayout(0, 12));
        histTab.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel histHeader = new JPanel(new BorderLayout());
        histHeader.setOpaque(false);
        JLabel histTitle = new JLabel("Historique des approvisionnements");
        histTitle.setFont(AppTheme.FONT_SUBTITLE);
        JButton refreshBtn = UIUtils.createSecondaryButton("Actualiser");
        refreshBtn.addActionListener(e -> loadHistorique());
        histHeader.add(histTitle, BorderLayout.WEST);
        histHeader.add(refreshBtn, BorderLayout.EAST);

        historiqueModel = new DefaultTableModel(
                new String[]{"N°", "Réf. Facture", "Date", "Fournisseur", "Saisi par", "Qté Totale", "Montant Achat"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable histTable = new JTable(historiqueModel);
        UIUtils.styleTable(histTable);
        histTable.getColumnModel().getColumn(5).setCellRenderer(center);
        histTable.getColumnModel().getColumn(6).setCellRenderer(rightBold);

        histTab.add(histHeader, BorderLayout.NORTH);
        histTab.add(new JScrollPane(histTable), BorderLayout.CENTER);

        tabs.addTab("Nouvel Approvisionnement", saisieTab);
        tabs.addTab("Historique des Approvisionnements", histTab);

        add(tabs, BorderLayout.CENTER);
        generateDefaultRef();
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

    private void generateDefaultRef() {
        String code = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"));
        refFactureField.setText("FAC-" + code);
    }

    public void loadData() {
        try {
            fournisseurCombo.removeAllItems();
            for (Fournisseur f : fournisseurDAO.findAll("")) {
                fournisseurCombo.addItem(f);
            }

            medicamentCombo.removeAllItems();
            for (Medicament m : medicamentDAO.findAll("", false)) {
                medicamentCombo.addItem(m);
            }

            loadHistorique();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur chargement approvisionnements : " + e.getMessage(),
                    "Erreur SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadHistorique() {
        try {
            historiqueModel.setRowCount(0);
            for (Object[] row : approDAO.getHistoriqueApprovisionnements()) {
                historiqueModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur historique approvisionnements : " + e.getMessage(),
                    "Erreur SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addLine() {
        Medicament med = (Medicament) medicamentCombo.getSelectedItem();
        if (med == null) return;

        int qte = (Integer) quantiteSpinner.getValue();
        double prixAchat;
        try {
            prixAchat = Double.parseDouble(prixAchatField.getText().trim().replace(",", "."));
            if (prixAchat <= 0) {
                JOptionPane.showMessageDialog(this, "Le prix d'achat doit être supérieur à 0.",
                        "Attention", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir un prix d'achat valide (ex: 18.50).",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Fusionner si le médicament existe déjà dans la liste
        for (LigneApprovisionnement l : lignes) {
            if (l.getIdMedicament() == med.getIdMedicament()) {
                l.setQuantiteRecue(l.getQuantiteRecue() + qte);
                l.setPrixAchatUnitaire(prixAchat);
                refreshTable();
                prixAchatField.setText("");
                return;
            }
        }

        lignes.add(new LigneApprovisionnement(med.getIdMedicament(), med.getNomMedicament(), qte, prixAchat));
        refreshTable();
        prixAchatField.setText("");
    }

    private void clearForm() {
        lignes.clear();
        refreshTable();
        generateDefaultRef();
    }

    private void refreshTable() {
        lignesModel.setRowCount(0);
        double total = 0;
        for (LigneApprovisionnement l : lignes) {
            total += l.getSousTotal();
            lignesModel.addRow(new Object[]{
                    l.getNomMedicament(),
                    String.format("%.2f", l.getPrixAchatUnitaire()),
                    l.getQuantiteRecue(),
                    String.format("%.2f", l.getSousTotal())
            });
        }
        totalLabel.setText(String.format("%.2f DH", total));
    }

    private void handleSaveAppro() {
        Fournisseur f = (Fournisseur) fournisseurCombo.getSelectedItem();
        String ref = refFactureField.getText().trim();

        if (f == null || ref.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un fournisseur et saisir une référence de facture.",
                    "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (lignes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ajoutez au moins un médicament reçu avant d'enregistrer.",
                    "Liste vide", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idAppro = approDAO.enregistrerApprovisionnement(
                    currentUser.getIdUtilisateur(), f.getIdFournisseur(), ref, lignes);
            JOptionPane.showMessageDialog(this,
                    "Approvisionnement #" + idAppro + " enregistré !\nLes quantités en stock ont été mises à jour.",
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadData();
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cette référence de facture existe déjà. Veuillez saisir une référence unique.",
                    "Doublon facture", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur SQL : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}