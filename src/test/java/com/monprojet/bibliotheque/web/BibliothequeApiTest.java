package com.monprojet.bibliotheque.web;

import com.monprojet.bibliotheque.BibliothequeApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = BibliothequeApplication.class)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bibliotheque-api-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
public class BibliothequeApiTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void doitCreerLivreEtRetourner201() throws Exception {
        // Given
        String livreJson = """
                {
                    "isbn": "978-2070360024",
                    "titre": "L'Étranger",
                    "auteur": "Albert Camus",
                    "exemplaires": 3
                }
                """;

        // When / Then
        mockMvc.perform(post("/livres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(livreJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/livres/1"))
                .andExpect(jsonPath("$.titre").value("L'Étranger"));
    }

    // 2. Livre introuvable -> 404, JSON avec un champ message
    @Test
    void doitRetourner404QuandLivreIntrouvable() throws Exception {
        mockMvc.perform(get("/livres/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut").value(404))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    // 3. Donnée invalide -> 400
    @Test
    void doitRetourner400QuandTitreLivreVide() throws Exception {
        String livreInvalideJson = """
                {
                    "isbn": "978-2070360024",
                    "titre": "",
                    "auteur": "Albert Camus",
                    "exemplaires": 1
                }
                """;

        mockMvc.perform(post("/livres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(livreInvalideJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400))
                .andExpect(jsonPath("$.message", containsString("titre")));
    }

    @Test
    void doitRetourner400QuandExemplairesEstZero() throws Exception {
        mockMvc.perform(post("/livres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "isbn": "978-2070360024",
                                    "titre": "L'Étranger",
                                    "auteur": "Albert Camus",
                                    "exemplaires": 0
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void doitRetourner400QuandEmailNeContientPasArobase() throws Exception {
        mockMvc.perform(post("/membres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nom": "Alice",
                                    "email": "alice.example.test"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void doitRetourner400QuandIdMembreEstAbsent() throws Exception {
        mockMvc.perform(post("/emprunts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "idLivre": 1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void doitRetourner409QuandEmailEstDejaUtilise() throws Exception {
        String membreJson = """
                {
                    "nom": "Alice",
                    "email": "alice@example.test"
                }
                """;

        mockMvc.perform(post("/membres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(membreJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/membres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(membreJson))
                .andExpect(status().isConflict());
    }

    // 4. Doublon -> 409 sur le second POST avec le même ISBN
    @Test
    void doitRetourner409QuandDoublonIsbn() throws Exception {
        String livreJson = """
                {
                    "isbn": "978-2070360024",
                    "titre": "L'Étranger",
                    "auteur": "Albert Camus",
                    "exemplaires": 2
                }
                """;

        // Premier ajout : succès
        mockMvc.perform(post("/livres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(livreJson))
                .andExpect(status().isCreated());

        // Second ajout avec le même ISBN : conflit
        mockMvc.perform(post("/livres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(livreJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statut").value(409));
    }

    // 5. Emprunt réussi -> 201, puis GET /livres/1 montre exemplairesDisponibles à 0
    @Test
    void doitCreerEmpruntEtDecrementerDisponibilite() throws Exception {
        creerLivre("978-1111111111", "Dune", 1);
        creerMembre("Alice", "alice@polytech.fr");

        String empruntJson = """
                {
                    "idLivre": 1,
                    "idMembre": 1
                }
                """;

        mockMvc.perform(post("/emprunts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(empruntJson))
                .andExpect(status().isCreated());

        // Vérification que le stock disponible est passé à 0
        mockMvc.perform(get("/livres/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exemplairesDisponibles").value(0));
    }

    // 6. Livre indisponible -> 409
    @Test
    void doitRetourner409QuandLivreIndisponible() throws Exception {
        creerLivre("978-2222222222", "1984", 1); // ID = 1 (1 seul exemplaire)
        creerMembre("Alice", "alice@polytech.fr"); // ID = 1
        creerMembre("Bob", "bob@polytech.fr");     // ID = 2

        // Alice emprunte l'unique exemplaire
        mockMvc.perform(post("/emprunts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idLivre": 1, "idMembre": 1}
                                """))
                .andExpect(status().isCreated());

        // Bob essaie d'emprunter le même livre
        mockMvc.perform(post("/emprunts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idLivre": 1, "idMembre": 2}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statut").value(409));
    }

    // 7. Double retour -> 200 puis 409
    @Test
    void doitRetourner200Puis409LorsDunDoubleRetour() throws Exception {
        creerLivre("978-3333333333", "Fondation", 2); // ID = 1
        creerMembre("Alice", "alice@polytech.fr");     // ID = 1

        // Création de l'emprunt (ID = 1)
        mockMvc.perform(post("/emprunts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"idLivre": 1, "idMembre": 1}
                                """))
                .andExpect(status().isCreated());

        // Premier retour : succès (200)
        mockMvc.perform(post("/emprunts/1/retour"))
                .andExpect(status().isOk());

        // Second retour : déjà rendu -> conflit (409)
        mockMvc.perform(post("/emprunts/1/retour"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statut").value(409));
    }

    // --- Méthodes utilitaires privées pour alléger les tests ---

    private void creerLivre(String isbn, String titre, int exemplaires) throws Exception {
        String json = """
                {
                    "isbn": "%s",
                    "titre": "%s",
                    "auteur": "Auteur Test",
                    "exemplaires": %d
                }
                """.formatted(isbn, titre, exemplaires);

        mockMvc.perform(post("/livres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    private void creerMembre(String nom, String email) throws Exception {
        String json = """
                {
                    "nom": "%s",
                    "email": "%s"
                }
                """.formatted(nom, email);

        mockMvc.perform(post("/membres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }
}
