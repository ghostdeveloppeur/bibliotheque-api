package com.monprojet.bibliotheque.depot.jpa;

import com.monprojet.bibliotheque.domaine.Membre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembreRepository extends JpaRepository<Membre, Long> {
}
