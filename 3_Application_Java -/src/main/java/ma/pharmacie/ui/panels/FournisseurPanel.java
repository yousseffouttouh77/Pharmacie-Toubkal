package ma.pharmacie.ui.panels;

import ma.pharmacie.dao.FournisseurDAO;
import ma.pharmacie.model.Fournisseur;
import ma.pharmacie.ui.theme.AppTheme;
import ma.pharmacie.ui.theme.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class FournisseurPanel extends JPanel {

    private final FournisseurDAO fournisseurDAO = new FournisseurDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;

    private final JTextField nomField = UIUtils.createTextField("Nom du laboratoire / fournisseur");
    private final JTextField telField = UIUtils.createTextField("Ex: 0522456789");
    private final JTextField mailField = UIUtils.createTextField("Ex: contact@labo.ma");
    private final JTextField adresseField = UIUtils.createTextField("Adresse complète");

    private List<Fournisseur> currentList = new ArrayList<>();
    private Integer selectedId = null;

    public FournisseurPanel() {
        setLayout(new BorderLayout(18, 0));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // ================= GAUCHE : RECHERCHE + TABLEAU =================
        JPanel leftCard = UIUtils.createCardPanel(new BorderLayout(0, 14));

        searchField = UIUtils.createTextField("Rechercher un fournisseur par nom, téléphone ou email...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { loadData(); }
            public void removeUpdate(DocumentEvent e) { loadData(); }
            public void changedUpdate(DocumentEvent e) { loadData(); }
        });

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Fournisseur", "Téléphone", "Email", "Adresse"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillForm(currentList.get(table.getSelectedRow()));
            }
        });

        leftCard.add(searchField, BorderLayout.NORTH);
        leftCard.add(new JScrollPane(table), BorderLayout.CENTER);

        // ================= DROITE : FORMULAIRE =================
        JPanel formCard = UIUtils.createCardPanel(new BorderLayout(0, 14));
        formCard.setPreferredSize(new Dimension(320, 0));

        JLabel title = new JLabel("Fiche Fournisseur");
        title.setFont(AppTheme.FONT_SUBTITLE);
        title.setForeground(AppTheme.PRIMARY);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        addField(fields, "Nom du fournisseur *", nomField);
        addField(fields, "Téléphone *", telField);
        addField(fields, "Email", mailField);
        addField(fields, "Adresse", adresseField);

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

        formCard.add(title, BorderLayout.NORTH);
        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(btnGrid, BorderLayout.SOUTH);

        add(leftCard, BorderLayout.CENTER);
        add(formCard, BorderLayout.EAST);

        loadData();
    }

    private void addField(JPanel parent, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_SMALL);
        lbl.setForeground(AppTheme.TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));
        parent.add(field);
        parent.add(Box.createVerticalStrut(12));
    }

    public void loadData() {
        try {
            currentList = fournisseurDAO.findAll(searchField.getText());
            tableModel.setRowCount(0);
            for (Fournisseur f : currentList) {
                tableModel.addRow(new Object[]{
                        f.getIdFournisseur(),
                        f.getNomFournisseur(),
                        f.getTelephoneFournisseur(),
                        f.getMailFournisseur(),
                        f.getAdresseFournisseur()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur SQL : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillForm(Fournisseur f) {
        selectedId = f.getIdFournisseur();
        nomField.setText(f.getNomFournisseur());
        telField.setText(f.getTelephoneFournisseur());
        mailField.setText(f.getMailFournisseur() != null ? f.getMailFournisseur() : "");
        adresseField.setText(f.getAdresseFournisseur() != null ? f.getAdresseFournisseur() : "");
    }

    private void clearForm() {
        selectedId = null;
        nomField.setText("");
        telField.setText("");
        mailField.setText("");
        adresseField.setText("");
        table.clearSelection();
    }

    private void handleSave(boolean isUpdate) {
        if (isUpdate && selectedId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un fournisseur dans le tableau.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nomField.getText().trim().isEmpty() || telField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom et le téléphone sont obligatoires.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Fournisseur f = new Fournisseur(
                isUpdate ? selectedId : 0,
                nomField.getText(),
                telField.getText(),
                adresseField.getText(),
                mailField.getText()
        );

        try {
            if (isUpdate) {
                fournisseurDAO.update(f);
                JOptionPane.showMessageDialog(this, "Fournisseur modifié avec succès !");
            } else {
                fournisseurDAO.insert(f);
                JOptionPane.showMessageDialog(this, "Fournisseur ajouté avec succès !");
            }
            clearForm();
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur SQL : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un fournisseur à supprimer.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Supprimer définitivement ce fournisseur ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            fournisseurDAO.delete(selectedId);
            clearForm();
            loadData();
            JOptionPane.showMessageDialog(this, "Fournisseur supprimé.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this,
                    "Impossible de supprimer ce fournisseur : il est lié à des approvisionnements existants.",
                    "Suppression bloquée", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur SQL : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}