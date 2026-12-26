package com.monprojet.bibliotheque.depot.jpa;

import com.monprojet.bibliotheque.BibliothequeApplication;
import com.monprojet.bibliotheque.domaine.Emprunt;
import com.monprojet.bibliotheque.domaine.Livre;
import com.monprojet.bibliotheque.domaine.Membre;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ContextConfiguration;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@ContextConfiguration(classes = BibliothequeApplication.class)
class DepotJpaTest {

    @Autowired
    private LivreRepository livreRepository;

    @Autowired
    private MembreRepository membreRepository;

    @Autowired
    private EmpruntRepository empruntRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistrerUnLivrePuisLeRetrouverParIdentifiant() {
        Livre livre = new Livre("Dune", "Frank Herbert", "978-2266320488", 3);

        Livre sauvegarde = livreRepository.saveAndFlush(livre);
        Livre relu = livreRepository.findById(sauvegarde.getId()).orElseThrow();

        assertNotNull(sauvegarde.getId());
        assertEquals(livre.getTitre(), relu.getTitre());
        assertEquals(livre.getAuteur(), relu.getAuteur());
        assertEquals(livre.getIsbn(), relu.getIsbn());
        assertEquals(livre.getExemplairesTotal(), relu.getExemplairesTotal());
        assertEquals(livre.getExemplairesDisponibles(), relu.getExemplairesDisponibles());
    }

    @Test
    void enregistrerDeuxLivresAvecLeMemeIsbnLeveUneException() {
        livreRepository.saveAndFlush(new Livre("Dune", "Frank Herbert", "978-2266320488", 3));

        assertThrows(DataIntegrityViolationException.class,
                () -> livreRepository.saveAndFlush(
                        new Livre("Dune bis", "Autre auteur", "978-2266320488", 1)));
    }

    @Test
    void enregistrerUnEmpruntLieAuLivreEtAuMembre() {
        Livre livre = livreRepository.saveAndFlush(
                new Livre("Dune", "Frank Herbert", "978-2266320488", 3));
        Membre membre = membreRepository.saveAndFlush(
                new Membre("Alice", "alice@example.test", LocalDate.of(2026, 1, 10)));

        Emprunt emprunt = empruntRepository.saveAndFlush(
                new Emprunt(livre, membre, LocalDate.of(2026, 1, 10)));
        entityManager.clear();

        Emprunt relu = empruntRepository.findById(emprunt.getId()).orElseThrow();
        assertEquals(livre.getId(), relu.getLivre().getId());
        assertEquals(membre.getId(), relu.getMembre().getId());
    }

    @Test
    void marquerUnEmpruntCommeRenduPuisLeRelireConserveLaDate() {
        Livre livre = livreRepository.saveAndFlush(
                new Livre("Dune", "Frank Herbert", "978-2266320488", 3));
        Membre membre = membreRepository.saveAndFlush(
                new Membre("Alice", "alice@example.test", LocalDate.of(2026, 1, 10)));
        Emprunt emprunt = empruntRepository.saveAndFlush(
                new Emprunt(livre, membre, LocalDate.of(2026, 1, 10)));
        LocalDate dateRetour = LocalDate.of(2026, 1, 20);

        emprunt.marquerCommeRendu(dateRetour);
        empruntRepository.saveAndFlush(emprunt);
        entityManager.clear();

        Emprunt relu = empruntRepository.findById(emprunt.getId()).orElseThrow();
        assertEquals(dateRetour, relu.getDateRetourEffective());
    }
}
