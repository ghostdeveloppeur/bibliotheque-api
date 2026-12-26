package com.monprojet.bibliotheque.depot.jpa;

import com.monprojet.bibliotheque.domaine.Emprunt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {
}
