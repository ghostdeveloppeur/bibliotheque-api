package com.monprojet.bibliotheque.web;

import com.monprojet.bibliotheque.domaine.Emprunt;
import com.monprojet.bibliotheque.service.Bibliotheque;
import com.monprojet.bibliotheque.web.dto.EmpruntRequest;
import com.monprojet.bibliotheque.web.dto.EmpruntResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/emprunts")
public class EmpruntController {

    private final Bibliotheque bibliotheque;

    public EmpruntController(Bibliotheque bibliotheque) {
        this.bibliotheque = bibliotheque;
    }

    @GetMapping
    public List<EmpruntResponse> listerEmprunts() {
        LocalDate aujourdhui = LocalDate.now();
        return bibliotheque.listerEmprunts().stream()
                .map(emprunt -> EmpruntResponse.de(emprunt, aujourdhui))
                .toList();
    }

    @PostMapping
    public ResponseEntity<EmpruntResponse> creerEmprunt(@Valid @RequestBody EmpruntRequest request) {
        LocalDate aujourdhui = LocalDate.now();
        Emprunt emprunt = bibliotheque.emprunter(
                request.idMembre(),
                request.idLivre(),
                aujourdhui
        );
        EmpruntResponse response = EmpruntResponse.de(emprunt, aujourdhui);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(emprunt.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @PostMapping("/{id}/retour")
    public EmpruntResponse rendreEmprunt(@PathVariable Long id) {
        LocalDate aujourdhui = LocalDate.now();
        Emprunt emprunt = bibliotheque.rendre(id, aujourdhui);
        return EmpruntResponse.de(emprunt, aujourdhui);
    }
}
