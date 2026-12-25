package com.monprojet.bibliotheque.web.dto;
import java.time.LocalDateTime;

public record ErreurResponse(
        LocalDateTime horodatage,
        int statut,
        String message,
        String chemin
) {
    public ErreurResponse(int statut, String message, String chemin) {
        this(LocalDateTime.now(), statut, message, chemin);
    }
}