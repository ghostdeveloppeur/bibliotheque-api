package com.monprojet.bibliotheque.exception;

public class EmpruntDejaRenduException extends BibliothequeException {
    public EmpruntDejaRenduException(String titreLivre, String nomMembre) {
        super("L'emprunt de « " + titreLivre + " » par " + nomMembre + " est déjà rendu");
    }
}
