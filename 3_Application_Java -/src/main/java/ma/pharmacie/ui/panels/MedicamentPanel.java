package ma.pharmacie.ui.panels;

import ma.pharmacie.dao.CategorieDAO;
import ma.pharmacie.dao.MedicamentDAO;
import ma.pharmacie.model.Categorie;
import ma.pharmacie.model.Medicament;
import ma.pharmacie.ui.theme.AppTheme;
import ma.pharmacie.ui.theme.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class MedicamentPanel extends JPanel {

    private final MedicamentDAO medicamentDAO = new MedicamentDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;
    private final JCheckBox lowStockCheck;

    private final JTextField nomField = UIUtils.createTextField("Ex: Doliprane 1000mg");
    private final JComboBox<Categorie> categorieCombo = new JComboBox<>();
    private final JTextField codeBarreField = UIUtils.createTextField("Ex: 6118000010099");
    private final JTextField prixField = UIUtils.createTextField("Ex: 25.50");
    private final JTextField stockField = UIUtils.createTextField("Ex: 40");
    private final JTextField seuilField = UIUtils.createTextField("Ex: 10");
    private final JTextField expirationField = UIUtils.createTextField("AAAA-MM-JJ (ex: 2028-06-30)");

    private List<Medicament> currentList = new ArrayList<>();
    private Integer selectedId = null;

    public MedicamentPanel() {
        setLayout(new BorderLayout(18, 0));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // ================= GAUCHE : BARRE RECHERCHE + TABLEAU =================
        JPanel leftCard = UIUtils.createCardPanel(new BorderLayout(0, 14));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        searchField = UIUtils.createTextField("ID (#12), nom, code-barres ou catégorie…");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { loadData(); }
            public void removeUpdate(DocumentEvent e) { loadData(); }
            public void changedUpdate(DocumentEvent e) { loadData(); }
        });

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightTools.setOpaque(false);

        lowStockCheck = new JCheckBox("Stock faible uniquement");
        lowStockCheck.setOpaque(false);
        lowStockCheck.setFont(AppTheme.FONT_BOLD);
        lowStockCheck.setForeground(AppTheme.DANGER);
        lowStockCheck.addActionListener(e -> loadData());

        JButton addCatBtn = UIUtils.createSecondaryButton("+ Catégorie");
        addCatBtn.addActionListener(e -> handleAddCategorie());

        rightTools.add(lowStockCheck);
        rightTools.add(addCatBtn);

        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(rightTools, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{"Médicament", "Catégorie", "Prix (DH)", "Stock", "Seuil", "Expiration", "État", "ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(7).setMaxWidth(60);

        // Rendu centré + badge d'état coloré
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(center);
        table.getColumnModel().getColumn(4).setCellRenderer(center);
        table.getColumnModel().getColumn(5).setCellRenderer(center);

        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(AppTheme.FONT_BOLD);
                String status = String.valueOf(val);
                setForeground("STOCK FAIBLE".equals(status) ? AppTheme.DANGER : AppTheme.SUCCESS);
                return this;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillForm(currentList.get(table.getSelectedRow()));
            }
        });

        leftCard.add(toolbar, BorderLayout.NORTH);
        leftCard.add(new JScrollPane(table), BorderLayout.CENTER);

        // ================= DROITE : FORMULAIRE CRUD =================
        JPanel formCard = UIUtils.createCardPanel(new BorderLayout(0, 12));
        formCard.setPreferredSize(new Dimension(330, 0));

        JLabel formTitle = new JLabel("Fiche Médicament");
        formTitle.setFont(AppTheme.FONT_SUBTITLE);
        formTitle.setForeground(AppTheme.PRIMARY);

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setOpaque(false);
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));

        categorieCombo.setFont(AppTheme.FONT_REGULAR);
        categorieCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        categorieCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        addField(fieldsPanel, "Nom du médicament *", nomField);
        addLabel(fieldsPanel, "Catégorie *");
        fieldsPanel.add(categorieCombo);
        fieldsPanel.add(Box.createVerticalStrut(10));
        addField(fieldsPanel, "Code-barre (optionnel)", codeBarreField);
        addField(fieldsPanel, "Prix unitaire (DH) *", prixField);
        addField(fieldsPanel, "Quantité en stock *", stockField);
        addField(fieldsPanel, "Seuil minimal d'alerte *", seuilField);
        addField(fieldsPanel, "Date d'expiration (AAAA-MM-JJ) *", expirationField);

        JScrollPane formScroll = new JScrollPane(fieldsPanel);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);

        // Boutons d'actions
        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setOpaque(false);

        JButton addBtn = UIUtils.createButton("Ajouter", AppTheme.PRIMARY);
        JButton updateBtn = UIUtils.createButton("Modifier", AppTheme.INFO);
        JButton deleteBtn = UIUtils.createButton("Supprimer", AppTheme.DANGER);
        JButton clearBtn = UIUtils.createSecondaryButton("Vider");

        addBtn.addActionListener(e -> handleSave(false));
        updateBtn.addActionListener(e -> handleSave(true));
        deleteBtn.addActionListener(e -> handleDelete());
        clearBtn.addActionListener(e -> clearForm());

        btnGrid.add(addBtn);
        btnGrid.add(updateBtn);
        btnGrid.add(deleteBtn);
        btnGrid.add(clearBtn);

        formCard.add(formTitle, BorderLayout.NORTH);
        formCard.add(formScroll, BorderLayout.CENTER);
        formCard.add(btnGrid, BorderLayout.SOUTH);

        add(leftCard, BorderLayout.CENTER);
        add(formCard, BorderLayout.EAST);

        loadCategories();
        loadData();
    }

    private void addLabel(JPanel parent, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppTheme.FONT_SMALL);
        lbl.setForeground(AppTheme.TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));
    }

    private void addField(JPanel parent, String label, JTextField field) {
        addLabel(parent, label);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(field);
        parent.add(Box.createVerticalStrut(10));
    }

    public void loadCategories() {
        try {
            Categorie selected = (Categorie) categorieCombo.getSelectedItem();
            categorieCombo.removeAllItems();
            for (Categorie c : categorieDAO.findAll()) {
                categorieCombo.addItem(c);
            }
            if (selected != null) {
                categorieCombo.setSelectedItem(selected);
            }
        } catch (Exception e) {
            showError("Impossible de charger les catégories : " + e.getMessage());
        }
    }

    public void loadData() {
        try {
            currentList = medicamentDAO.findAll(searchField.getText(), lowStockCheck.isSelected());
            tableModel.setRowCount(0);
            for (Medicament m : currentList) {
                tableModel.addRow(new Object[]{
                        m.getNomMedicament(),
                        m.getNomCategorie(),
                        String.format("%.2f", m.getPrixUnitaire()),
                        m.getQuantiteStock(),
                        m.getSeuilMinimal(),
                        m.getDateExpiration() != null ? m.getDateExpiration().toString() : "-",
                        m.isStockFaible() ? "STOCK FAIBLE" : "OK", m.getIdMedicament()
                });
            }
        } catch (Exception e) {
            showError("Erreur chargement médicaments : " + e.getMessage());
        }
    }

    private void fillForm(Medicament m) {
        selectedId = m.getIdMedicament();
        nomField.setText(m.getNomMedicament());
        categorieCombo.setSelectedItem(new Categorie(m.getIdCategorie(), m.getNomCategorie()));
        codeBarreField.setText(m.getCodeBarre() != null ? m.getCodeBarre() : "");
        prixField.setText(String.valueOf(m.getPrixUnitaire()));
        stockField.setText(String.valueOf(m.getQuantiteStock()));
        seuilField.setText(String.valueOf(m.getSeuilMinimal()));
        expirationField.setText(m.getDateExpiration() != null ? m.getDateExpiration().toString() : "");
    }

    private void clearForm() {
        selectedId = null;
        nomField.setText("");
        codeBarreField.setText("");
        prixField.setText("");
        stockField.setText("");
        seuilField.setText("10");
        expirationField.setText("");
        table.clearSelection();
    }

    private void handleSave(boolean isUpdate) {
        if (isUpdate && selectedId == null) {
            showError("Veuillez d'abord sélectionner un médicament dans le tableau.");
            return;
        }
        String nom = nomField.getText().trim();
        Categorie cat = (Categorie) categorieCombo.getSelectedItem();
        if (nom.isEmpty() || cat == null) {
            showError("Le nom du médicament et la catégorie sont obligatoires.");
            return;
        }

        double prix;
        int stock, seuil;
        LocalDate expDate;
        try {
            prix = Double.parseDouble(prixField.getText().trim().replace(",", "."));
            stock = Integer.parseInt(stockField.getText().trim());
            seuil = Integer.parseInt(seuilField.getText().trim());
            if (prix <= 0 || stock < 0 || seuil < 0) {
                showError("Le prix doit être > 0 et le stock/seuil doivent être >= 0.");
                return;
            }
        } catch (NumberFormatException ex) {
            showError("Veuillez saisir des valeurs numériques valides pour le prix, le stock et le seuil.");
            return;
        }

        try {
            expDate = LocalDate.parse(expirationField.getText().trim());
        } catch (DateTimeParseException ex) {
            showError("Format de date invalide. Utilisez AAAA-MM-JJ (ex: 2028-06-30).");
            return;
        }

        Medicament m = new Medicament(
                isUpdate ? selectedId : 0,
                cat.getIdCategorie(),
                cat.getNomCategorie(),
                nom,
                codeBarreField.getText().trim(),
                prix, stock, seuil, expDate
        );

        try {
            if (isUpdate) {
                medicamentDAO.update(m);
                JOptionPane.showMessageDialog(this, "Médicament modifié avec succès !");
            } else {
                medicamentDAO.insert(m);
                JOptionPane.showMessageDialog(this, "Médicament ajouté avec succès !");
            }
            clearForm();
            loadData();
        } catch (SQLIntegrityConstraintViolationException ex) {
            showError("Ce code-barre existe déjà pour un autre médicament.");
        } catch (Exception ex) {
            showError("Erreur SQL : " + ex.getMessage());
        }
    }

    private void handleDelete() {
        if (selectedId == null) {
            showError("Veuillez sélectionner un médicament à supprimer.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Supprimer définitivement ce médicament ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            medicamentDAO.delete(selectedId);
            clearForm();
            loadData();
            JOptionPane.showMessageDialog(this, "Médicament supprimé.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            showError("Impossible de supprimer ce médicament : il est déjà lié à des ventes ou approvisionnements.");
        } catch (Exception ex) {
            showError("Erreur SQL : " + ex.getMessage());
        }
    }

    private void handleAddCategorie() {
        String nom = JOptionPane.showInputDialog(this, "Nom de la nouvelle catégorie :", "Nouvelle Catégorie", JOptionPane.PLAIN_MESSAGE);
        if (nom == null || nom.trim().isEmpty()) return;
        try {
            categorieDAO.insert(nom);
            loadCategories();
            JOptionPane.showMessageDialog(this, "Catégorie ajoutée !");
        } catch (SQLIntegrityConstraintViolationException ex) {
            showError("Cette catégorie existe déjà.");
        } catch (Exception ex) {
            showError("Erreur SQL : " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Attention", JOptionPane.WARNING_MESSAGE);
    }
}