package com.monprojet.bibliotheque.depot.jpa;

import com.monprojet.bibliotheque.depot.Depot;
import com.monprojet.bibliotheque.domaine.AvecIdentifiant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public class DepotJpa<T extends AvecIdentifiant> implements Depot<T> {
    private final JpaRepository<T, Long> repository;

    public DepotJpa(JpaRepository<T, Long> repository) {
        this.repository = repository;
    }

    @Override
    public T enregistrer(T element) {
        return repository.save(element);
    }

    @Override
    public Optional<T> trouverParId(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<T> listerTous() {
        return repository.findAll();
    }

    @Override
    public void supprimer(Long id) {
        repository.deleteById(id);
    }
}
