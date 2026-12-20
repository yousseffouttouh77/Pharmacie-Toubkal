package ma.pharmacie.model;

public class LigneVente {
    private final int idMedicament;
    private final String nomMedicament;
    private int quantite;
    private final double prixUnitaire;

    public LigneVente(int idMedicament, String nomMedicament, int quantite, double prixUnitaire) {
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    public int getIdMedicament() { return idMedicament; }
    public String getNomMedicament() { return nomMedicament; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public double getSousTotal() { return quantite * prixUnitaire; }
}