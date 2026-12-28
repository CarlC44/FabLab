
package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fablab.EtatTache;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.EtatTache
 * EtatTache}.
 *
 * @author Kanaan Anthony
 * @see fablab.EtatTache
 */

class TestEtatTache {

  /**
   * Verifie que l'etat PREPARATION existe.
   */
  @Test
  void testPreparation() {

    assertEquals(EtatTache.PREPARATION, EtatTache.valueOf("PREPARATION"));
  }

  /**
   * Verifie que l'etat PLANIFIEE existe.
   */
  @Test
  void testPlanifiee() {

    assertEquals(EtatTache.PLANIFIEE, EtatTache.valueOf("PLANIFIEE"));
  }

  /**
   * Verifie que l'etat VALIDEE existe.
   */
  @Test
  void testValidee() {

    assertEquals(EtatTache.VALIDEE, EtatTache.valueOf("VALIDEE"));
  }

  /**
   * Verifie que l'etat EXECUTEE existe.
   */
  @Test
  void testExecutee() {

    assertEquals(EtatTache.EXECUTEE, EtatTache.valueOf("EXECUTEE"));
  }

  /**
   * Verifie que l'etat ABANDONNE existe.
   */
  @Test
  void testAbandonne() {

    assertEquals(EtatTache.ABANDONNE, EtatTache.valueOf("ABANDONNE"));
  }
}
