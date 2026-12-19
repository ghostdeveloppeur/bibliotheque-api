package com.monprojet.bibliotheque;

import com.monprojet.bibliotheque.depot.DepotEnMemoire;
import com.monprojet.bibliotheque.domaine.Livre;
import com.monprojet.bibliotheque.domaine.Membre;
import com.monprojet.bibliotheque.service.Bibliotheque;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDate;

@SpringBootApplication
public class BibliothequeApplication {

    public static void main(String[] args) {SpringApplication.run(BibliothequeApplication.class, args);}

}
