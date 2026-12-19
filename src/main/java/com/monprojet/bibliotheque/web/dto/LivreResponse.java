package com.monprojet.bibliotheque.web.dto;

import com.monprojet.bibliotheque.domaine.Livre;

public record LivreResponse(
        Long id,
        String titre,
        String auteur,
        String isbn,
        int exemplairesTotal,
        int exemplairesDisponibles,
        String couvertureUrl
) {
    public static LivreResponse de(Livre livre) {
        return new LivreResponse(
                livre.getId(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.getIsbn(),
                livre.getExemplairesTotal(),
                livre.getExemplairesDisponibles(),
                livre.getCouvertureUrl()
        );
    }
}


