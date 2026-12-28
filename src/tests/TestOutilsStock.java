package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.CategorieEquipement;
import fablab.Consommable;
import fablab.Equipement;
import fablab.Fablab;
import fablab.OutilsStock;
import fablab.Tache;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.OutilsStock OutilsStock}.
 *
 * @author Yohann Guyot
 * @see fablab.OutilsStock
 */
class TestOutilsStock {

  /**
   * Un fablab pour les tests.
   */
  private Fablab fablab;

  /**
   * Un consommable.
   */
  private Consommable consommable;

  /**
   * Un équipement pour créer des tâches.
   */
  private Equipement equipement;

  /**
   * Initialise un fablab avec un consommable en stock.
   *
   * @throws Exception ne peut pas être levée ici
   */
  @BeforeEach
  void setUp() throws Exception {
    fablab = new Fablab();
    consommable = new Consommable("PLA", "Filament", 12.0, 586, "g", true);
    fablab.ajouterConsommable(consommable);
    fablab.ajouterExemplaires(consommable, 2);
    equipement = new Equipement("Prusa", "Imprimante",
        CategorieEquipement.IMPRIMANTE_FILAMENT, 8.0);
  }

  /**
   * Ajoute au fablab une tâche qui réserve une quantité du consommable.
   *
   * @param identifiant l'identifiant de la tâche
   * @param quantite la quantité réservée
   * @return la tâche créée
   */
  private Tache reserver(int identifiant, int quantite) {
    Tache tache = new Tache(identifiant, "a@mail.fr", equipement, "tâche");
    tache.ajouterConsommableReserve(consommable, quantite);
    fablab.ajouterTache(tache);
    return tache;
  }

  /**
   * Vérifie qu'un consommable inconnu donne null.
   */
  @Test
  void testConsommableInconnu() {
    Consommable inconnu = new Consommable("X", "", 1, 10, "g", true);
    assertNull(OutilsStock.quantitesDisponibles(fablab, inconnu));
  }

  /**
   * Vérifie les quantités sans aucune réservation.
   */
  @Test
  void testSansReservation() {
    assertEquals(List.of(586, 586),
        OutilsStock.quantitesDisponibles(fablab, consommable));
  }

  /**
   * Vérifie qu'une réservation partielle diminue le premier exemplaire.
   */
  @Test
  void testReservationPartielle() {
    reserver(1, 120);
    assertEquals(List.of(466, 586),
        OutilsStock.quantitesDisponibles(fablab, consommable));
  }

  /**
   * Vérifie que plusieurs réservations se cumulent.
   */
  @Test
  void testReservationsCumulees() {
    reserver(1, 120);
    reserver(2, 80);
    assertEquals(List.of(386, 586),
        OutilsStock.quantitesDisponibles(fablab, consommable));
  }

  /**
   * Vérifie qu'une réservation qui déborde sur le second exemplaire fait
   * disparaître le premier.
   */
  @Test
  void testReservationSurPlusieursExemplaires() {
    reserver(1, 600);
    assertEquals(List.of(572),
        OutilsStock.quantitesDisponibles(fablab, consommable));
  }

  /**
   * Vérifie que tout réserver donne une liste vide.
   */
  @Test
  void testToutReserve() {
    reserver(1, 1172);
    assertTrue(OutilsStock.quantitesDisponibles(fablab, consommable)
        .isEmpty());
  }

  /**
   * Vérifie que les réservations d'une tâche exécutée ne sont plus déduites.
   */
  @Test
  void testTacheExecutee() {
    reserver(1, 120).executer();
    assertEquals(List.of(586, 586),
        OutilsStock.quantitesDisponibles(fablab, consommable));
  }
}
