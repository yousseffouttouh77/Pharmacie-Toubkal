package ma.pharmacie.model;

public class LigneApprovisionnement {
    private final int idMedicament;
    private final String nomMedicament;
    private int quantiteRecue;
    private double prixAchatUnitaire;

    public LigneApprovisionnement(int idMedicament, String nomMedicament, int quantiteRecue, double prixAchatUnitaire) {
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.quantiteRecue = quantiteRecue;
        this.prixAchatUnitaire = prixAchatUnitaire;
    }

    public int getIdMedicament() { return idMedicament; }
    public String getNomMedicament() { return nomMedicament; }
    public int getQuantiteRecue() { return quantiteRecue; }
    public void setQuantiteRecue(int quantiteRecue) { this.quantiteRecue = quantiteRecue; }
    public double getPrixAchatUnitaire() { return prixAchatUnitaire; }
    public void setPrixAchatUnitaire(double prixAchatUnitaire) { this.prixAchatUnitaire = prixAchatUnitaire; }
    public double getSousTotal() { return quantiteRecue * prixAchatUnitaire; }
}