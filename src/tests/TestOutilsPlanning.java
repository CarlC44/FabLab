package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.CategorieEquipement;
import fablab.Equipement;
import fablab.Fablab;
import fablab.OutilsPlanning;
import fablab.Tache;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.OutilsPlanning OutilsPlanning}.
 *
 * @author Yohann Guyot
 * @see fablab.OutilsPlanning
 */
class TestOutilsPlanning {

  /**
   * Un lundi.
   */
  private static final LocalDate LUNDI = LocalDate.of(2027, 1, 4);

  /**
   * Un fablab pour les tests.
   */
  private Fablab fablab;

  /**
   * Un équipement.
   */
  private Equipement equipement;

  /**
   * Instancie un fablab et un équipement.
   *
   * @throws Exception ne peut pas être levée ici
   */
  @BeforeEach
  void setUp() throws Exception {
    fablab = new Fablab();
    equipement = new Equipement("Prusa", "Imprimante",
        CategorieEquipement.IMPRIMANTE_FILAMENT, 8.0);
    fablab.ajouterEquipement(equipement);
  }

  /**
   * Vérifie que LUNDI sert bien de référence de lundi.
   */
  @Test
  void testReferenceLundi() {
    assertEquals(java.time.DayOfWeek.MONDAY, LUNDI.getDayOfWeek());
  }

  /**
   * Vérifie les jours d'ouverture (Lundi-Vendredi).
   */
  @Test
  void testJoursOuvres() {
    for (int i = 0; i < 5; i++) {
      assertTrue(OutilsPlanning.estJourOuvre(LUNDI.plusDays(i)));
    }
  }

  /**
   * Verifie les jours fermés (Samedi & Dimanche).
   */
  @Test
  void testWeekEndNonOuvre() {
    assertFalse(OutilsPlanning.estJourOuvre(LUNDI.plusDays(5)));
    assertFalse(OutilsPlanning.estJourOuvre(LUNDI.plusDays(6)));
  }

  /**
   * Vérifie la validité des périodes.
   */
  @Test
  void testPeriodeValide() {
    assertTrue(OutilsPlanning.periodeValide(LUNDI, LUNDI));
    assertTrue(OutilsPlanning.periodeValide(LUNDI, LUNDI.plusDays(3)));
    assertFalse(OutilsPlanning.periodeValide(LUNDI.plusDays(1), LUNDI));
    assertFalse(OutilsPlanning.periodeValide(null, LUNDI));
    assertFalse(OutilsPlanning.periodeValide(LUNDI, null));
  }

  /**
   * Vérifie le comptage sur une semaine complète.
   */
  @Test
  void testNombreJoursOuvresSemaine() {
    assertEquals(5, OutilsPlanning.nombreJoursOuvres(LUNDI, LUNDI.plusDays(6)));
  }

  /**
   * Vérifie le comptage des jours à cheval avec un week-end.
   */
  @Test
  void testNombreJoursOuvresWeekEnd() {
    assertEquals(2, OutilsPlanning.nombreJoursOuvres(LUNDI.plusDays(4),
        LUNDI.plusDays(7)));
  }

  /**
   * Vérifie qu'un week-end seul est égale à 0.
   */
  @Test
  void testNombreJoursOuvresAucun() {
    assertEquals(0, OutilsPlanning.nombreJoursOuvres(LUNDI.plusDays(5),
        LUNDI.plusDays(6)));
  }

  /**
   * Vérifie qu'une période invalide renvoie 0.
   */
  @Test
  void testNombreJoursOuvresPeriodeInvalide() {
    assertEquals(0, OutilsPlanning.nombreJoursOuvres(LUNDI.plusDays(1), LUNDI));
    assertEquals(0, OutilsPlanning.nombreJoursOuvres(null, LUNDI));
  }

  /**
   * Vérifie qu'une journée dure 9h.
   */
  @Test
  void testMinutesJournee() {
    assertEquals(540, OutilsPlanning.MINUTES_JOURNEE);
  }

  /**
   * Vérifie le calcul des minutes.
   */
  @Test
  void testMinutesOccupeesDansLaJournee() {
    assertEquals(120, OutilsPlanning.minutesOccupeesJour(
        LUNDI.atTime(10, 0), 120, LUNDI));
  }

  /**
   * Vérifie que la partie avant 9h n'est pas comptée.
   */
  @Test
  void testMinutesOccupeesAvantOuverture() {
    assertEquals(60, OutilsPlanning.minutesOccupeesJour(
        LUNDI.atTime(8, 0), 120, LUNDI));
  }

  /**
   * Vérifie que la partie après 18h n'est pas comptée.
   */
  @Test
  void testMinutesOccupeesApresFermeture() {
    assertEquals(60, OutilsPlanning.minutesOccupeesJour(
        LUNDI.atTime(17, 0), 120, LUNDI));
  }

  /**
   * Vérifie qu'un créneau invalide renvoie 0.
   */
  @Test
  void testMinutesOccupeesHorsJournee() {
    assertEquals(0, OutilsPlanning.minutesOccupeesJour(
        LUNDI.atTime(19, 0), 60, LUNDI));
    assertEquals(0, OutilsPlanning.minutesOccupeesJour(
        LUNDI.atTime(10, 0), 60, LUNDI.plusDays(1)));
  }

  /**
   * Vérifie qu'un créneau égale à 9h est accepté.
   */
  @Test
  void testCreneauJourneeComplete() {
    assertTrue(OutilsPlanning.creneauDansHoraires(LUNDI.atTime(9, 0), 540));
  }

  /**
   * Vérifie qu'un créneau avant 9h est refusé.
   */
  @Test
  void testCreneauTropTot() {
    assertFalse(OutilsPlanning.creneauDansHoraires(LUNDI.atTime(8, 59), 60));
  }

  /**
   * Vérifie qu'un créneau avant 18h (inclu) est accepté.
   */
  @Test
  void testCreneauTropTard() {
    assertFalse(OutilsPlanning.creneauDansHoraires(LUNDI.atTime(17, 0), 61));
    assertTrue(OutilsPlanning.creneauDansHoraires(LUNDI.atTime(17, 0), 60));
  }

  /**
   * Vérifie la détection de chevauchement.
   */
  @Test
  void testChevauche() {
    LocalDateTime dix = LUNDI.atTime(10, 0);
    assertTrue(OutilsPlanning.chevauche(dix, 120, LUNDI.atTime(11, 0), 60));
    assertTrue(OutilsPlanning.chevauche(dix, 60, dix, 60));
  }

  /**
   * Vérifie que des créneaux disjoints ne se chevauchent pas.
   */
  @Test
  void testNeChevauchePas() {
    LocalDateTime dix = LUNDI.atTime(10, 0);
    assertFalse(OutilsPlanning.chevauche(dix, 60, LUNDI.atTime(11, 0), 60));
    assertFalse(OutilsPlanning.chevauche(dix, 60, LUNDI.atTime(14, 0), 60));
  }

  /**
   * Vérifie que les tâches planifiées d'un équipement sont triées par date et
   * ne contiennent ni tâche non planifiée ni tâche d'un autre équipement.
   */
  @Test
  void testTachesPlanifiees() {
    Equipement autre = new Equipement("Laser", "Découpe",
        CategorieEquipement.DECOUPEUSE_LASER, 20.0);
    Tache tard = new Tache(1, "a@mail.fr", equipement, "tard");
    Tache tot = new Tache(2, "a@mail.fr", equipement, "tôt");
    Tache ailleurs = new Tache(4, "a@mail.fr", autre, "autre");
    tard.planifier(LUNDI.atTime(15, 0), 60);
    tot.planifier(LUNDI.atTime(9, 0), 60);
    ailleurs.planifier(LUNDI.atTime(10, 0), 60);
    fablab.ajouterTache(tard);
    fablab.ajouterTache(tot);
    fablab.ajouterTache(ailleurs);
    Tache nonPlanifiee = new Tache(3, "a@mail.fr", equipement, "rien");
    fablab.ajouterTache(nonPlanifiee);
    List<Tache> taches = OutilsPlanning.tachesPlanifiees(fablab, equipement);
    assertEquals(2, taches.size());
    assertSame(tot, taches.get(0));
    assertSame(tard, taches.get(1));
  }
}
