package com.monprojet.bibliotheque.web.dto;

import com.monprojet.bibliotheque.domaine.Emprunt;

import java.time.LocalDate;

public record EmpruntResponse(long id, long idLivre, String titreLivre, long idMembre, String nomMembre, LocalDate dateEmprunt, LocalDate dateRetourPrevue, LocalDate dateRetourEffective, boolean enCours, boolean enRetard) {
    public static EmpruntResponse de(Emprunt emprunt, LocalDate dateDuJour) {
        boolean enCours = emprunt.estEnCours();

        boolean enRetard = emprunt.estEnRetard(dateDuJour);

        return new EmpruntResponse(
                emprunt.getId(),
                emprunt.getLivre().getId(),
                emprunt.getLivre().getTitre(),
                emprunt.getMembre().getId(),
                emprunt.getMembre().getNom(),
                emprunt.getDateEmprunt(),
                emprunt.getDateRetourPrevue(),
                emprunt.getDateRetourEffective(),
                enCours,
                enRetard
        );
    }
}
