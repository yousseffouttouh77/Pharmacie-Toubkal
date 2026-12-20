package ma.pharmacie.model;

public class Fournisseur {
    private int idFournisseur;
    private String nomFournisseur;
    private String telephoneFournisseur;
    private String adresseFournisseur;
    private String mailFournisseur;

    public Fournisseur() {}

    public Fournisseur(int idFournisseur, String nomFournisseur, String telephoneFournisseur,
                       String adresseFournisseur, String mailFournisseur) {
        this.idFournisseur = idFournisseur;
        this.nomFournisseur = nomFournisseur;
        this.telephoneFournisseur = telephoneFournisseur;
        this.adresseFournisseur = adresseFournisseur;
        this.mailFournisseur = mailFournisseur;
    }

    public int getIdFournisseur() { return idFournisseur; }
    public void setIdFournisseur(int idFournisseur) { this.idFournisseur = idFournisseur; }

    public String getNomFournisseur() { return nomFournisseur; }
    public void setNomFournisseur(String nomFournisseur) { this.nomFournisseur = nomFournisseur; }

    public String getTelephoneFournisseur() { return telephoneFournisseur; }
    public void setTelephoneFournisseur(String telephoneFournisseur) { this.telephoneFournisseur = telephoneFournisseur; }

    public String getAdresseFournisseur() { return adresseFournisseur; }
    public void setAdresseFournisseur(String adresseFournisseur) { this.adresseFournisseur = adresseFournisseur; }

    public String getMailFournisseur() { return mailFournisseur; }
    public void setMailFournisseur(String mailFournisseur) { this.mailFournisseur = mailFournisseur; }

    @Override
    public String toString() {
        return nomFournisseur;
    }
}