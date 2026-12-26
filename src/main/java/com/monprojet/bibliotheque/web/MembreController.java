package com.monprojet.bibliotheque.web;

import com.monprojet.bibliotheque.domaine.Emprunt;
import com.monprojet.bibliotheque.domaine.Livre;
import com.monprojet.bibliotheque.domaine.Membre;
import com.monprojet.bibliotheque.service.Bibliotheque;
import com.monprojet.bibliotheque.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/membres")
public class MembreController {
    private final Bibliotheque bibliotheque;

    public MembreController(Bibliotheque bibliotheque) {
        this.bibliotheque = bibliotheque;
    }

    @GetMapping
    public List<MembreResponse> listerMembres() {
        return bibliotheque.listerMembres().stream()
                .map(MembreResponse::de)
                .toList();
    }

    @GetMapping("/{id}")
    public MembreResponse trouverMembre(@PathVariable("id") long id) {
        Membre membre = bibliotheque.trouverMembre(id);
        return MembreResponse.de(membre);
    }

    @PostMapping
    public ResponseEntity<MembreResponse> ajouterLivre(@Valid @RequestBody MembreRequest request) {
        Membre membreCree = bibliotheque.inscrireMembre(request.nom(), request.email());
        MembreResponse response = MembreResponse.de(membreCree);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(membreCree.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}/emprunts")
    public List<EmpruntResponse> empruntsEnCoursDuMembre(@PathVariable("id") long id) {
        LocalDate aujourdhui = LocalDate.now();
        return bibliotheque.historiqueDuMembre(id).stream()
                .map(emprunt -> EmpruntResponse.de(emprunt, aujourdhui))
                .toList();
    }

}
