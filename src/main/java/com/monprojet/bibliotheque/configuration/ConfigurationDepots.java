package com.monprojet.bibliotheque.configuration;

import com.monprojet.bibliotheque.depot.Depot;
import com.monprojet.bibliotheque.depot.jpa.DepotJpa;
import com.monprojet.bibliotheque.depot.jpa.EmpruntRepository;
import com.monprojet.bibliotheque.depot.jpa.LivreRepository;
import com.monprojet.bibliotheque.depot.jpa.MembreRepository;
import com.monprojet.bibliotheque.domaine.Emprunt;
import com.monprojet.bibliotheque.domaine.Livre;
import com.monprojet.bibliotheque.domaine.Membre;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationDepots {

    @Bean
    public Depot<Livre> configLivre(LivreRepository repository) {
        return new DepotJpa<>(repository);
    }

    @Bean
    public Depot<Membre> configMembre(MembreRepository repository) {
        return new DepotJpa<>(repository);
    }

    @Bean
    public Depot<Emprunt> configEmprunt(EmpruntRepository repository) {
        return new DepotJpa<>(repository);
    }

}
