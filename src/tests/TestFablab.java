package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.CategorieEquipement;
import fablab.Consommable;
import fablab.Equipement;
import fablab.Fablab;
import fablab.InformationPersonnelle;
import fablab.Tache;
import fablab.Utilisateur;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.Fablab Fablab}.
 *
 * @author Yohann Guyot
 * @see fablab.Fablab
 */
class TestFablab {

  /**
   * Un fablab vide.
   */
  private Fablab fablab;

  /**
   * Un équipement non encore ajouté au fablab.
   */
  private Equipement equipement;

  /**
   * Un consommable de 500 unités non encore ajouté au fablab.
   */
  private Consommable consommable;

  /**
   * Instancie un fablab vide, un équipement et un consommable.
   *
   * @throws Exception ne peut pas être levée ici
   */
  @BeforeEach
  void setUp() throws Exception {
    fablab = new Fablab();
    equipement = new Equipement("Prusa", "Imprimante",
        CategorieEquipement.IMPRIMANTE_FILAMENT, 8.0);
    consommable = new Consommable("PLA", "Filament", 12.0, 500, "g", true);
  }

  /**
   * Vérifie l'état d'un fablab neuf.
   */
  @Test
  void testEtatInitial() {
    assertTrue(fablab.getEquipements().isEmpty());
    assertTrue(fablab.getConsommables().isEmpty());
    assertTrue(fablab.getUtilisateurs().isEmpty());
    assertTrue(fablab.getTaches().isEmpty());
    assertNotNull(fablab.getGestionnaire());
    assertNotNull(fablab.getDateCourante());
    assertNull(fablab.getUtilisateurConnecte());
  }

  /**
   * Vérifie l'ajout et la recherche d'un équipement.
   */
  @Test
  void testAjouterEquipement() {
    assertTrue(fablab.ajouterEquipement(equipement));
    assertSame(equipement, fablab.getEquipement("Prusa"));
    assertEquals(1, fablab.getEquipements().size());
  }

  /**
   * Vérifie qu'on ne peut pas ajouter deux équipements de même nom.
   */
  @Test
  void testAjouterEquipementDoublon() {
    fablab.ajouterEquipement(equipement);
    Equipement autre = new Equipement("Prusa", "Autre",
        CategorieEquipement.DECOUPEUSE_LASER, 1.0);
    assertFalse(fablab.ajouterEquipement(autre));
    assertEquals(1, fablab.getEquipements().size());
  }

  /**
   * Vérifie qu'on ne peut pas ajouter un équipement null.
   */
  @Test
  void testAjouterEquipementNull() {
    assertFalse(fablab.ajouterEquipement(null));
  }

  /**
   * Vérifie qu'un équipement inconnu n'est pas trouvé.
   */
  @Test
  void testEquipementInconnu() {
    assertNull(fablab.getEquipement("Inconnu"));
  }

  /**
   * Vérifie que modifier l'ensemble retourné ne modifie pas le fablab.
   */
  @Test
  void testCopieEquipements() {
    fablab.ajouterEquipement(equipement);
    fablab.getEquipements().clear();
    assertEquals(1, fablab.getEquipements().size());
  }

  /**
   * Vérifie l'ajout et la recherche d'un consommable.
   */
  @Test
  void testAjouterConsommable() {
    assertTrue(fablab.ajouterConsommable(consommable));
    assertSame(consommable, fablab.getConsommable("PLA"));
    assertTrue(fablab.existeConsommable(consommable));
    assertEquals(0, fablab.quantiteStock(consommable));
  }

  /**
   * Vérifie qu'on ne peut pas ajouter deux consommables de même nom.
   */
  @Test
  void testAjouterConsommableDoublon() {
    fablab.ajouterConsommable(consommable);
    Consommable autre = new Consommable("PLA", "x", 1.0, 10, "g", false);
    assertFalse(fablab.ajouterConsommable(autre));
    assertFalse(fablab.ajouterConsommable(null));
    assertEquals(1, fablab.getConsommables().size());
  }

  /**
   * Vérifie qu'un consommable non ajouté n'existe pas dans le fablab.
   */
  @Test
  void testConsommableInconnu() {
    assertFalse(fablab.existeConsommable(consommable));
    assertFalse(fablab.existeConsommable(null));
    assertNull(fablab.getQuantitesStock(consommable));
  }

  /**
   * Vérifie l'ajout d'exemplaires dans le stock.
   */
  @Test
  void testAjouterExemplaires() {
    fablab.ajouterConsommable(consommable);
    assertTrue(fablab.ajouterExemplaires(consommable, 2));
    List<Integer> quantites = fablab.getQuantitesStock(consommable);
    assertEquals(2, quantites.size());
    assertEquals(500, quantites.get(0));
    assertEquals(1000, fablab.quantiteStock(consommable));
  }

  /**
   * Vérifie le refus d'ajouter des exemplaires d'un consommable inconnu ou en
   * nombre invalide.
   */
  @Test
  void testAjouterExemplairesInvalides() {
    assertFalse(fablab.ajouterExemplaires(consommable, 1));
    fablab.ajouterConsommable(consommable);
    assertFalse(fablab.ajouterExemplaires(consommable, 0));
    assertFalse(fablab.ajouterExemplaires(consommable, -3));
    assertEquals(0, fablab.quantiteStock(consommable));
  }

  /**
   * Vérifie que la consommation du stock se répartit sur plusieurs exemplaires
   * et supprime les exemplaires vides.
   */
  @Test
  void testConsommerStock() {
    fablab.ajouterConsommable(consommable);
    fablab.ajouterExemplaires(consommable, 2);
    assertTrue(fablab.consommerStock(consommable, 700));
    List<Integer> quantites = fablab.getQuantitesStock(consommable);
    assertEquals(1, quantites.size());
    assertEquals(300, quantites.get(0));
  }

  /**
   * Vérifie qu'on ne peut pas consommer plus que le stock ni une quantité
   * invalide.
   */
  @Test
  void testConsommerStockInvalide() {
    fablab.ajouterConsommable(consommable);
    fablab.ajouterExemplaires(consommable, 1);
    assertFalse(fablab.consommerStock(consommable, 501));
    assertFalse(fablab.consommerStock(consommable, 0));
    assertFalse(fablab.consommerStock(consommable, -5));
    assertEquals(500, fablab.quantiteStock(consommable));
  }

  /**
   * Vérifie que consommer tout le stock le vide complètement.
   */
  @Test
  void testConsommerToutLeStock() {
    fablab.ajouterConsommable(consommable);
    fablab.ajouterExemplaires(consommable, 1);
    assertTrue(fablab.consommerStock(consommable, 500));
    assertTrue(fablab.getQuantitesStock(consommable).isEmpty());
  }

  /**
   * Vérifie que les réservations d'une tâche réduisent la quantité disponible.
   */
  @Test
  void testQuantiteReservee() {
    fablab.ajouterConsommable(consommable);
    fablab.ajouterExemplaires(consommable, 2);
    Tache tache = new Tache(fablab.creerIdentifiantTache(), "a@mail.fr",
        equipement, "Pièce");
    tache.ajouterConsommableReserve(consommable, 200);
    fablab.ajouterTache(tache);
    assertEquals(200, fablab.quantiteReservee(consommable));
    assertEquals(800, fablab.quantiteDisponible(consommable));
    assertEquals(1000, fablab.quantiteStock(consommable));
  }

  /**
   * Vérifie que les réservations d'une tâche exécutée ne comptent plus.
   */
  @Test
  void testQuantiteReserveeTacheExecutee() {
    fablab.ajouterConsommable(consommable);
    fablab.ajouterExemplaires(consommable, 1);
    Tache tache = new Tache(1, "a@mail.fr", equipement, "Pièce");
    tache.ajouterConsommableReserve(consommable, 200);
    fablab.ajouterTache(tache);
    tache.executer();
    assertEquals(0, fablab.quantiteReservee(consommable));
  }

  /**
   * Vérifie que les identifiants de tâches sont uniques et croissants.
   */
  @Test
  void testIdentifiantsTaches() {
    assertEquals(1, fablab.creerIdentifiantTache());
    assertEquals(2, fablab.creerIdentifiantTache());
  }

  /**
   * Vérifie l'ajout, la recherche et la suppression d'une tâche.
   */
  @Test
  void testGestionTaches() {
    Tache tache = new Tache(1, "a@mail.fr", equipement, "Pièce");
    assertTrue(fablab.ajouterTache(tache));
    assertSame(tache, fablab.getTache(1));
    assertEquals(1, fablab.getTaches().size());
    assertTrue(fablab.supprimerTache(1));
    assertNull(fablab.getTache(1));
    assertFalse(fablab.supprimerTache(1));
  }

  /**
   * Vérifie qu'on ne peut pas ajouter deux tâches de même identifiant.
   */
  @Test
  void testAjouterTacheDoublon() {
    fablab.ajouterTache(new Tache(1, "a@mail.fr", equipement, "Une"));
    assertFalse(fablab.ajouterTache(
        new Tache(1, "b@mail.fr", equipement, "Autre")));
    assertFalse(fablab.ajouterTache(null));
    assertEquals(1, fablab.getTaches().size());
  }

  /**
   * Vérifie l'ajout et la recherche d'utilisateurs, et l'unicité de l'email.
   */
  @Test
  void testUtilisateurs() {
    Utilisateur luke = new Utilisateur("luke@mail.fr", "1234",
        new InformationPersonnelle("Skywalker", "Luke"));
    assertTrue(fablab.ajouterUtilisateur(luke));
    assertSame(luke, fablab.getUtilisateur("luke@mail.fr"));
    Utilisateur copie = new Utilisateur("luke@mail.fr", "autre",
        new InformationPersonnelle("Vador", "Dark"));
    assertFalse(fablab.ajouterUtilisateur(copie));
    assertFalse(fablab.ajouterUtilisateur(null));
    assertNull(fablab.getUtilisateur("inconnu@mail.fr"));
    assertEquals(1, fablab.getUtilisateurs().size());
  }

  /**
   * Vérifie la modification de la date courante, et que null est ignoré.
   */
  @Test
  void testDateCourante() {
    LocalDateTime date = LocalDateTime.of(2027, 1, 5, 10, 0);
    fablab.setDateCourante(date);
    assertEquals(date, fablab.getDateCourante());
    fablab.setDateCourante(null);
    assertEquals(date, fablab.getDateCourante());
  }

  /**
   * Vérifie la gestion de l'utilisateur connecté.
   */
  @Test
  void testUtilisateurConnecte() {
    Utilisateur luke = new Utilisateur("luke@mail.fr", "1234",
        new InformationPersonnelle("Skywalker", "Luke"));
    fablab.setUtilisateurConnecte(luke);
    assertSame(luke, fablab.getUtilisateurConnecte());
    fablab.setUtilisateurConnecte(null);
    assertNull(fablab.getUtilisateurConnecte());
  }
}
