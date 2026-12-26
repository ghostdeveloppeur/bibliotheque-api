package com.monprojet.bibliotheque.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record LivreRequest(
        Long id,
        @NotBlank(message = "Le titre est obligatoire") String titre,
        @NotBlank(message = "L'auteur est obligatoire") String auteur,
        @NotBlank(message = "L'ISBN est obligatoire") String isbn,
        @Min(value = 1, message = "Le nombre d'exemplaires doit être au moins 1") int exemplaires,
        String couvertureUrl) {
}