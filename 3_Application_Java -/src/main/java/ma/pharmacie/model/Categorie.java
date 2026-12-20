package ma.pharmacie.model;

import java.util.Objects;

public class Categorie {
    private int idCategorie;
    private String nomCategorie;

    public Categorie() {}

    public Categorie(int idCategorie, String nomCategorie) {
        this.idCategorie = idCategorie;
        this.nomCategorie = nomCategorie;
    }

    public int getIdCategorie() { return idCategorie; }
    public void setIdCategorie(int idCategorie) { this.idCategorie = idCategorie; }

    public String getNomCategorie() { return nomCategorie; }
    public void setNomCategorie(String nomCategorie) { this.nomCategorie = nomCategorie; }

    @Override
    public String toString() {
        return nomCategorie;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categorie)) return false;
        return idCategorie == ((Categorie) o).idCategorie;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCategorie);
    }
}