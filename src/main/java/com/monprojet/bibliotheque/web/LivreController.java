package com.monprojet.bibliotheque.web;

import com.monprojet.bibliotheque.domaine.Livre;
import com.monprojet.bibliotheque.service.Bibliotheque;
import com.monprojet.bibliotheque.web.dto.LivreRequest;
import com.monprojet.bibliotheque.web.dto.LivreResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/livres")
public class LivreController {
    private final Bibliotheque bibliotheque;

    public LivreController(Bibliotheque bibliotheque) {
        this.bibliotheque = bibliotheque;
    }

    @GetMapping
    public List<LivreResponse> listerLivres() {
        return bibliotheque.listerLivres()
                .stream()
                .map(LivreResponse::de)
                .toList();
    }

    @GetMapping("/{id}")
    public LivreResponse trouverLivre(@PathVariable Long id) {
        Livre livre = bibliotheque.trouverLivre(id);
        return LivreResponse.de(livre);
    }

    @PostMapping
    public ResponseEntity<LivreResponse> ajouterLivre(@Valid @RequestBody LivreRequest request) {
        Livre livreCree = bibliotheque.ajouterLivre(request.titre(), request.auteur(), request.isbn(), request.exemplaires());
        LivreResponse response = LivreResponse.de(livreCree);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(livreCree.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }
}
