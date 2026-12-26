package com.monprojet.bibliotheque.domaine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import com.monprojet.bibliotheque.exception.LivreIndisponibleException;

@Entity
@Table(name = "livres")
public class Livre implements AvecIdentifiant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String titre;
    @Column(nullable = false)
    private String auteur;
    @Column(nullable = false, unique = true)
    private String isbn;
    @Column(name = "exemplaires_total", nullable = false)
    private int exemplairesTotal;
    @Column(name = "exemplaires_disponibles", nullable = false)
    private int exemplairesDisponibles;
    @Column(name = "couverture_url")
    private String couvertureUrl;

    protected Livre() {
    }

    public Livre(String titre, String auteur, String isbn, int exemplairesTotal) {
        this.titre = Verifications.exigerNonVide(titre, "titre");
        this.auteur = Verifications.exigerNonVide(auteur, "auteur");
        this.isbn = Verifications.exigerNonVide(isbn, "isbn");
        if (exemplairesTotal < 1) {
            throw new IllegalArgumentException("Un livre doit avoir au moins 1 exemplaire");
        }
        this.exemplairesTotal = exemplairesTotal;
        this.exemplairesDisponibles = exemplairesTotal; // au départ, tout est en rayon
    }

    public boolean estDisponible() {
        return exemplairesDisponibles > 0;
    }

    public void emprunterUnExemplaire() {
        if (!estDisponible()) {
            throw new LivreIndisponibleException(titre);
        }
        exemplairesDisponibles--;
    }

    public void rendreUnExemplaire() {
        if (exemplairesDisponibles >= exemplairesTotal) {
            throw new IllegalStateException(
                    "Tous les exemplaires de « " + titre + " » sont déjà en rayon");
        }
        exemplairesDisponibles++;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getCouvertureUrl() {
        return null;
    }

    public int getExemplairesTotal() {
        return exemplairesTotal;
    }


    public int getExemplairesDisponibles() {
        return exemplairesDisponibles;
    }


    /** Deux livres sont les mêmes s'ils ont le même ISBN (identité « naturelle » du livre). */
    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof Livre)) {
            return false;
        }
        return isbn.equals(((Livre) autre).isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return "Livre{id=" + id + ", titre='" + titre + "', auteur='" + auteur + "', isbn='" + isbn
                + "', disponibles=" + exemplairesDisponibles + "/" + exemplairesTotal + "}";
    }
}