package com.monprojet.bibliotheque.depot.jpa;

import com.monprojet.bibliotheque.domaine.Livre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivreRepository extends JpaRepository<Livre, Long> {
}
