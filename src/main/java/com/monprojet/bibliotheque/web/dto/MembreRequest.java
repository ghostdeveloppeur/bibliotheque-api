package com.monprojet.bibliotheque.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record MembreRequest(
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email doit être valide") String email) {
}
