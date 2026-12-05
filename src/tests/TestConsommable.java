package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.Consommable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.Consommable Consommable}.
 *
 * @author Georgia Eraste
 * @see fablab.Consommable
 */
class TestConsommable {

  /**
   * Un consommable.
   */
  private Consommable consommable;

  /**
   * Instancie un consommable pour les tests.
   *
   * @throws Exception ne peut pas être levée ici
   */
  @BeforeEach
  void setUp() throws Exception {
    consommable =
        new Consommable("PLA Rouge", "Filament PLA", 12.0, 586, "g", true);
  }

  /**
   * Vérifie que les attributs du constructeur ont été initialisés correctement.
   */
  @Test
  void testConstructeur() {

    assertEquals("PLA Rouge", consommable.getNom());

    assertEquals("Filament PLA", consommable.getDescription());

    assertEquals(12.0, consommable.getPrixExemplaire());

    assertEquals(586, consommable.getQuantiteInitiale());

    assertEquals("g", consommable.getUnite());

    assertTrue(consommable.isSecable());
  }

  /**
   * Vérifie que deux consommables portant le même nom sont bien égaux.
   */
  @Test
  void testEquals() {

    Consommable autre =
        new Consommable("PLA Rouge", "Filament PLA", 12.0, 586, "g", true);

    assertTrue(consommable.equals(autre));
  }

  /**
   * Vérifie que deux consommables portant des noms différents ne sont pas
   * égaux.
   */
  @Test
  void testNotEquals() {

    Consommable autreNotEqual =
        new Consommable("PLA Bleu", "Autre", 20, 100, "g", false);

    assertTrue(!consommable.equals(autreNotEqual));
  }
}
