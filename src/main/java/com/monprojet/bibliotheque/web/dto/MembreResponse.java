package com.monprojet.bibliotheque.web.dto;

import com.monprojet.bibliotheque.domaine.Livre;
import com.monprojet.bibliotheque.domaine.Membre;

import java.time.LocalDate;

public record MembreResponse(Long id, String nom, String email, LocalDate dateInscription) {
    public static MembreResponse de(Membre membre) {
        return new MembreResponse(
                membre.getId(),
                membre.getNom(),
                membre.getEmail(),
                membre.getDateInscription()
        );
    }
}
