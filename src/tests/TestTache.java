package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.CategorieEquipement;
import fablab.Consommable;
import fablab.Equipement;
import fablab.EtatTache;
import fablab.Tache;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.Tache Tache}.
 *
 * @author Georgia Eraste
 * @see fablab.Tache
 */
class TestTache {
  /**
   * Une tache.
   */
  private Tache tache;

  /**
   * Un équipement associé à la tâche.
   */
  private Equipement equipement;

  /**
   * Instancie une tache pour les tests, ainsi qu'un équipement auquel la tâche
   * sera associée.
   *
   * @throws Exception ne peut pas être levée ici
   */
  @BeforeEach
  void setUp() throws Exception {
    equipement = new Equipement("Prusa", "Imprimante",
        CategorieEquipement.IMPRIMANTE_FILAMENT, 8.0);
    tache = new Tache(1, "test@mail.fr", equipement, "Pièce 3D");
  }

  /**
   * Vérifie que le constructeur initialise correctement les attributs de la
   * tâche.
   */
  @Test
  void testConstructeur() {
    assertEquals(1, tache.getIdentifiant());
    assertEquals("test@mail.fr", tache.getEmailCreateur());
    assertEquals(equipement, tache.getEquipement());
    assertEquals("Pièce 3D", tache.getDescription());
    assertEquals(EtatTache.PREPARATION, tache.getEtat());
    assertTrue(!tache.isPayee());
  }

  /**
   * Vérifie que l'état initial de la tâche est correctement initialisé.
   */
  @Test
  void testEtatInitial() {
    assertEquals(EtatTache.PREPARATION, tache.getEtat());
  }

  /**
   * Vérifie qu'un consommable attendu est ajouté.
   */
  @Test
  void testAjoutConsommableAttendu() {
    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);
    tache.ajouterConsommableAttendu(c, 150);
    assertEquals(150, tache.getConsommablesAttendus().get(c));
  }

  @Test
  void testAjoutMemeConsommableAttendu() {
    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);
    tache.ajouterConsommableAttendu(c, 100);
    tache.ajouterConsommableAttendu(c, 50);
    assertEquals(150, tache.getConsommablesAttendus().get(c));
  }

  /**
   * Vérifie qu'un consommable réservé est correctement stocké.
   */
  @Test
  void testAjoutConsommableReserve() {
    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);
    tache.ajouterConsommableReserve(c, 100);
    assertEquals(100, tache.getConsommablesReserves().get(c));
  }

  @Test
  void testAjoutMemeConsommableReserve() {
    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);
    tache.ajouterConsommableReserve(c, 100);
    tache.ajouterConsommableReserve(c, 50);
    assertEquals(150, tache.getConsommablesReserves().get(c));
  }


  /**
   * Vérifie que tous les consommables sont détectés comme réservés lorsqu'ils
   * le sont entièrement.
   */
  @Test
  void testTousConsommablesReserves() {
    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);
    tache.ajouterConsommableAttendu(c, 100);
    tache.ajouterConsommableReserve(c, 100);
    assertTrue(tache.tousConsommablesReserves());
  }

  /**
   * Vérifie que des consommables partiellement réservés ne sont pas considérés
   * comme totalement réservés.
   */
  @Test
  void testTousConsommablesNonReserves() {
    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);
    tache.ajouterConsommableAttendu(c, 100);
    tache.ajouterConsommableReserve(c, 50);
    assertTrue(!tache.tousConsommablesReserves());
  }

  /**
   * Vérifie le retrait partiel d'une réservation.
   */
  @Test
  void testRetirerConsommableReserve() {
    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);
    tache.ajouterConsommableReserve(c, 100);
    tache.retirerConsommableReserve(c, 20);
    assertEquals(80, tache.getConsommablesReserves().get(c));
  }

  /**
   * Vérifie qu'un consommable est retiré de la map lorsque sa quantité réservée
   * devient nulle.
   */
  @Test
  void testRetraitCompletReservation() {
    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);
    tache.ajouterConsommableReserve(c, 100);
    tache.retirerConsommableReserve(c, 100);
    assertTrue(!tache.getConsommablesReserves().containsKey(c));
  }

  @Test
  void testRetirerConsommableInexistant() {
    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);
    tache.retirerConsommableReserve(c, 50);
    assertTrue(tache.getConsommablesReserves().isEmpty());
  }

  @Test
  void testRetraitSuperieurReservation() {
    Consommable c = new Consommable("PLA", "", 10, 500, "g", true);
    tache.ajouterConsommableReserve(c, 50);
    tache.retirerConsommableReserve(c, 100);
    assertTrue(!tache.getConsommablesReserves().containsKey(c));
  }

  /**
   * Vérifie qu'une image peut être ajoutée à une tâche.
   */
  @Test
  void testAjoutImage() {
    tache.setImage("piece3d.png");
    assertEquals("piece3d.png", tache.getImage());
  }

  /**
   * Vérifie que la planification est correcte.
   */
  @Test
  void testPlanification() {
    tache.planifier(LocalDateTime.now(), 120);
    assertEquals(EtatTache.PLANIFIEE, tache.getEtat());
    assertTrue(tache.estPlanifiee());
  }

  @Test
  void testInformationsPlanification() {
    LocalDateTime date = LocalDateTime.of(2026, 12, 10, 14, 30);
    tache.planifier(date, 120);
    assertEquals(date, tache.getDebut());
    assertEquals(120, tache.getDuree());
  }

  /**
   * Vérifie que la validation à bien été passée.
   */
  @Test
  void testValidation() {
    tache.valider(20.0);
    assertTrue(tache.isPayee());
    assertEquals(20.0, tache.getPrixPaye());
    assertEquals(EtatTache.VALIDEE, tache.getEtat());
    assertTrue(tache.estValidee());
  }

  /**
   * Vérifie que la tâche a bien été exécutée.
   */
  @Test
  void testExecution() {
    tache.executer();
    assertEquals(EtatTache.EXECUTEE, tache.getEtat());
    assertTrue(tache.estExecutee());
  }

  /**
   * Vérifie l'égalité entre deux tâches de même identifiant.
   */
  @Test
  void testEquals() {
    Tache autre = new Tache(1, "autre@mail.fr", equipement, "Autre tâche");
    assertTrue(tache.equals(autre));
  }

  /**
   * Vérifie que deux tâches de différents identifiants sont différentes.
   */
  @Test
  void testNotEquals() {
    Tache autre = new Tache(2, "autre@mail.fr", equipement, "Autre tâche");
    assertTrue(!tache.equals(autre));
  }
}
