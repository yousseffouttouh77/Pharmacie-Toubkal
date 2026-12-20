package ma.pharmacie.model;

import java.time.LocalDate;

public class Medicament {
    private int idMedicament;
    private int idCategorie;
    private String nomCategorie;
    private String nomMedicament;
    private String codeBarre;
    private double prixUnitaire;
    private int quantiteStock;
    private int seuilMinimal;
    private LocalDate dateExpiration;

    public Medicament() {}

    public Medicament(int idMedicament, int idCategorie, String nomCategorie, String nomMedicament,
                      String codeBarre, double prixUnitaire, int quantiteStock, int seuilMinimal,
                      LocalDate dateExpiration) {
        this.idMedicament = idMedicament;
        this.idCategorie = idCategorie;
        this.nomCategorie = nomCategorie;
        this.nomMedicament = nomMedicament;
        this.codeBarre = codeBarre;
        this.prixUnitaire = prixUnitaire;
        this.quantiteStock = quantiteStock;
        this.seuilMinimal = seuilMinimal;
        this.dateExpiration = dateExpiration;
    }

    public int getIdMedicament() { return idMedicament; }
    public void setIdMedicament(int idMedicament) { this.idMedicament = idMedicament; }

    public int getIdCategorie() { return idCategorie; }
    public void setIdCategorie(int idCategorie) { this.idCategorie = idCategorie; }

    public String getNomCategorie() { return nomCategorie; }
    public void setNomCategorie(String nomCategorie) { this.nomCategorie = nomCategorie; }

    public String getNomMedicament() { return nomMedicament; }
    public void setNomMedicament(String nomMedicament) { this.nomMedicament = nomMedicament; }

    public String getCodeBarre() { return codeBarre; }
    public void setCodeBarre(String codeBarre) { this.codeBarre = codeBarre; }

    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int quantiteStock) { this.quantiteStock = quantiteStock; }

    public int getSeuilMinimal() { return seuilMinimal; }
    public void setSeuilMinimal(int seuilMinimal) { this.seuilMinimal = seuilMinimal; }

    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate dateExpiration) { this.dateExpiration = dateExpiration; }

    public boolean isStockFaible() {
        return quantiteStock < seuilMinimal;
    }

    @Override
    public String toString() {
        return nomMedicament + " (Stock : " + quantiteStock + ")";
    }
}