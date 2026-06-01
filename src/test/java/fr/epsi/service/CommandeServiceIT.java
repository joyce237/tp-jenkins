package fr.epsi.service;

import fr.epsi.model.Article;
import fr.epsi.model.Panier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CommandeServiceIT {

    private final CommandeService service = new CommandeService();

    @Test
    @DisplayName("Scénario complet : panier mixte → total → remise → catégorie PETITE")
    void pipeline_PanierMixte_CategorisationCorrecte() {
        // GIVEN
        Panier panier = new Panier();
        panier.ajouter(new Article("Stylo",  2.0), 10); // 20€
        panier.ajouter(new Article("Cahier", 5.0),  4); // 20€

        // WHEN
        double total       = service.calculerTotal(panier);
        double apresRemise = service.appliquerRemise(total, 10); // -10% → 36€
        String categorie   = service.categoriserCommande(apresRemise);

        // THEN
        assertEquals(40.0,     total,       0.001);
        assertEquals(36.0,     apresRemise, 0.001);
        assertEquals("PETITE", categorie);
    }

    @Test
    @DisplayName("Commande premium : ordinateur + accessoires → GRANDE")
    void pipeline_PanierPremium_CategorieGrande() {
        // GIVEN
        Panier panier = new Panier();
        panier.ajouter(new Article("Ordinateur", 800.0), 1);
        panier.ajouter(new Article("Souris",      30.0), 2);

        // WHEN
        double total       = service.calculerTotal(panier);   // 860€
        double apresRemise = service.appliquerRemise(total, 5); // 817€
        String categorie   = service.categoriserCommande(apresRemise);

        // THEN
        assertEquals(860.0,    total,       0.001);
        assertEquals(817.0,    apresRemise, 0.001);
        assertEquals("GRANDE", categorie);
    }

    @Test
    @DisplayName("Remise 100% → total zéro → PETITE")
    void pipeline_RemiseTotale_TotalZeroCategorisePetite() {
        // GIVEN
        Panier panier = new Panier();
        panier.ajouter(new Article("Cadeau", 150.0), 1);

        // WHEN
        double total       = service.calculerTotal(panier);
        double apresRemise = service.appliquerRemise(total, 100);
        String categorie   = service.categoriserCommande(apresRemise);

        // THEN
        assertEquals(0.0,      apresRemise, 0.001);
        assertEquals("PETITE", categorie);
    }
}
