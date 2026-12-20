package ma.pharmacie.model;

import java.time.LocalDateTime;

public class Utilisateur {
    private int idUtilisateur;
    private String nom;
    private String prenom;
    private String login;
    private String motDePasse;
    private String role;
    private LocalDateTime dateCreationCompte;
    private String etatCompte;

    public Utilisateur() {}

    public Utilisateur(int idUtilisateur, String nom, String prenom, String login,
                       String motDePasse, String role, LocalDateTime dateCreationCompte, String etatCompte) {
        this.idUtilisateur = idUtilisateur;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.motDePasse = motDePasse;
        this.role = role;
        this.dateCreationCompte = dateCreationCompte;
        this.etatCompte = etatCompte;
    }

    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDateTime getDateCreationCompte() { return dateCreationCompte; }
    public void setDateCreationCompte(LocalDateTime dateCreationCompte) { this.dateCreationCompte = dateCreationCompte; }

    public String getEtatCompte() { return etatCompte; }
    public void setEtatCompte(String etatCompte) { this.etatCompte = etatCompte; }

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}