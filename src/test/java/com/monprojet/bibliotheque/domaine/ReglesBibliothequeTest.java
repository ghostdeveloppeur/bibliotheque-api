package com.monprojet.bibliotheque.domaine;

import com.monprojet.bibliotheque.domaine.ReglesBibliotheque;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ReglesBibliothequeTest {
    @Test
    @DisplayName("S'assure que les deux valeurs sont strictement positives")
    void lesReglesChiffreesSontStrictementPositives() {
        assertTrue(ReglesBibliotheque.DUREE_EMPRUNT_JOURS > 0);
        assertTrue(ReglesBibliotheque.MAX_EMPRUNTS_PAR_MEMBRE > 0);
    }
}
