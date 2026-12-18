package com.monprojet.bibliotheque.exception;

public class MembreIntrouvableException extends BibliothequeException {
    public MembreIntrouvableException(Long id) {
        super("Membre introuvable (id = " + id + ")");
    }
}
