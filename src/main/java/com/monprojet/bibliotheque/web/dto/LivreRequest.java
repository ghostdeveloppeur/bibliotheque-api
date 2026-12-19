package com.monprojet.bibliotheque.web.dto;

public record LivreRequest(Long id, String titre, String auteur, String isbn, int exemplaires, String couvertureUrl) {
}