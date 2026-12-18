package com.monprojet.bibliotheque.configuration;

import com.monprojet.bibliotheque.depot.Depot;
import com.monprojet.bibliotheque.depot.DepotEnMemoire;
import com.monprojet.bibliotheque.domaine.Emprunt;
import com.monprojet.bibliotheque.domaine.Livre;
import com.monprojet.bibliotheque.domaine.Membre;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationDepots {

    @Bean
    public Depot<Livre> configLivre() {
        return new DepotEnMemoire<>();
    }

    @Bean
    public Depot<Membre> configMembre() {
        return new DepotEnMemoire<>();
    }

    @Bean
    public Depot<Emprunt> configEmprunt() {
        return new DepotEnMemoire<>();
    }

}
