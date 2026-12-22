package com.monprojet.bibliotheque.web;

import com.monprojet.bibliotheque.service.Bibliotheque;
import com.monprojet.bibliotheque.web.dto.EmpruntResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
