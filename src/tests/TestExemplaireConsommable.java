package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.Consommable;
import fablab.ExemplaireConsommable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.ExemplaireConsommable Message}.
 *
 * @author Carl Chrys
 * @see fablab.ExemplaireConsommable
 */
class TestExemplaireConsommable {

  /**
   * Creation d'un exemplaire.
   */
  private ExemplaireConsommable exemplaire;

  /**
   * Instancie l'exemplaire.
   *
   * @throws Exception ne sera pas levé
   */
  @BeforeEach
  void setUp() throws Exception {

    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);

    exemplaire = new ExemplaireConsommable(c);
  }

  /**
   * Vérifie la quantité initiale.
   */
  @Test
  void testQuantiteInitiale() {

    assertEquals(500, exemplaire.getQuantiteDisponible());
  }

  /**
   * Vérifie un retrait partiel.
   */
  @Test
  void testRetrait() {

    exemplaire.retirerQuantite(100);

    assertEquals(400, exemplaire.getQuantiteDisponible());
  }

  /**
   * Vérifier qu'on ne peux pas retirer une quantité supérieure à la quantité.
   * restante
   */
  @Test
  void testRetraitSuperieure() {

    exemplaire.retirerQuantite(600);

    assertTrue(exemplaire.getQuantiteDisponible() >= 0);
  }

  /**
   * Vérifier qu'on ne peux pas retirer une quantité négative.
   */
  @Test
  void testRetraitNegatif() {

    exemplaire.retirerQuantite(-100);

    assertTrue(exemplaire.getQuantiteDisponible() >= 0);
  }

  /**
   * Vérifie qu'un exemplaire vide est détecté.
   */
  @Test
  void testExemplaireVide() {

    exemplaire.retirerQuantite(500);

    assertTrue(exemplaire.estVide());
  }
}
