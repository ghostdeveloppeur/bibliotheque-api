package com.monprojet.bibliotheque.web.dto;

import jakarta.validation.constraints.NotNull;

public record EmpruntRequest(
        @NotNull(message = "L'identifiant du membre est obligatoire") Long idMembre,
        @NotNull(message = "L'identifiant du livre est obligatoire") Long idLivre) {
}
