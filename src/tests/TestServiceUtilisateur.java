package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import fablab.CategorieEquipement;
import fablab.Consommable;
import fablab.Equipement;
import fablab.Fablab;
import fablab.InformationPersonnelle;
import fablab.InterUtilisateur;
import fablab.Message;
import fablab.NonConnecteException;
import fablab.ServiceGestionnaire;
import fablab.ServiceUtilisateur;
import fablab.Tache;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests JUnit 5 de la façade utilisateur et de ses échanges avec le
 * gestionnaire.
 */
class TestServiceUtilisateur {

  private static final String EMAIL = "lea@mail.fr";
  private static final LocalDate LUNDI = LocalDate.of(2027, 1, 4);
  private static final LocalDateTime DEBUT = LUNDI.atTime(10, 0);

  private Fablab fablab;
  private InterUtilisateur service;
  private ServiceGestionnaire gestionnaire;
  private InformationPersonnelle info;
  private Equipement machine;
  private Consommable fil;

  /**
   * Un fablab avec une imprimante, deux bobines et aucun utilisateur connecté.
   */
  @BeforeEach
  void setUp() {
    fablab = new Fablab();
    service = new ServiceUtilisateur(fablab);
    gestionnaire = new ServiceGestionnaire(fablab);
    gestionnaire.changerDateHeure(LUNDI.atTime(8, 0));
    machine = gestionnaire.creerEquipement("Prusa", "Imprimante",
        CategorieEquipement.IMPRIMANTE_FILAMENT, 8);
    fil = gestionnaire.creerConsommable("PLA", "Filament", 12, 500, "g", true);
    gestionnaire.ajouterConsommableAutorise(machine, fil);
    gestionnaire.commanderExemplairesConsommable(fil, 2);
    info = new InformationPersonnelle("Martin", "Léa");
  }

  /**
   * Crée un compte puis ouvre sa session pour le test en cours.
   *
   * @param email l'adresse du compte à créer
   */
  private void inscrireEtConnecter(String email) {
    assertEquals(0, service.inscription(email, "1234", info));
    assertTrue(service.connexion(email, "1234"));
  }

  /**
   * Connecte Léa et crée une première tâche sans réservation.
   *
   * @return l'identifiant de la tâche créée
   * @throws NonConnecteException si la session n'est pas ouverte
   */
  private int creerTache() throws NonConnecteException {
    inscrireEtConnecter(EMAIL);
    int id = service.creerTache(machine, "Pièce");
    assertTrue(id > 0);
    return id;
  }

  /**
   * Vérifie l'inscription sans connexion automatique ni remplacement du compte.
   */
  @Test
  void testInscription() {
    assertEquals(0, service.inscription(EMAIL, "1234", info));
    assertNull(fablab.getUtilisateurConnecte());
    assertSame(info, fablab.getUtilisateur(EMAIL).getInformations());
    assertEquals(-1, service.inscription(EMAIL, "autre", info));
    assertEquals(1, fablab.getUtilisateurs().size());
    assertTrue(service.connexion(EMAIL, "1234"));
  }

  /** Vérifie les codes -2, -3 et -4 sans créer de compte. */
  @Test
  void testInscriptionInvalide() {
    assertEquals(-2, service.inscription(null, "1234", info));
    assertEquals(-2, service.inscription("   ", "1234", info));
    assertEquals(-2, service.inscription(EMAIL, null, info));
    assertEquals(-2, service.inscription(EMAIL, " ", info));
    assertEquals(-3, service.inscription(EMAIL, "1234", null));
    assertEquals(-3, service.inscription(EMAIL, "1234",
        new InformationPersonnelle("Martin", "")));
    assertEquals(-3, service.inscription(EMAIL, "1234",
        new InformationPersonnelle(null, "Léa")));
    assertEquals(-4, service.inscription("leamail.fr", "1234", info));
    assertEquals(-4, service.inscription("lea@@mail.fr", "1234", info));
    assertTrue(fablab.getUtilisateurs().isEmpty());
  }

  /** Refuse les espaces, tabulations et retours à la ligne dans l'adresse. */
  @Test
  void testEspacesDansAdresse() {
    assertEquals(-4, service.inscription("le\ta@mail.fr", "1234", info));
    assertEquals(-4, service.inscription("lea@mail.\nfr", "1234", info));
    assertEquals(-4, service.inscription("lea@ma il.fr", "1234", info));
    // Une tabulation seule correspond à un champ vide.
    assertEquals(-2, service.inscription("\t", "1234", info));
    assertTrue(fablab.getUtilisateurs().isEmpty());

    assertEquals(0, service.inscription("lea.m+tp@etu.mail.fr", "1234", info));
  }

  /** Un tiret est autorisé à l'intérieur d'un nom de domaine. */
  @Test
  void testDomaineEmail() {
    assertEquals(-4, service.inscription("lea@ma!l.fr", "1234", info));
    assertEquals(-4, service.inscription("lea@-mail.fr", "1234", info));
    assertEquals(-4, service.inscription("lea@mail-.fr", "1234", info));
    assertEquals(-4, service.inscription("lea@etu.-mail.fr", "1234", info));
    assertEquals(-4, service.inscription("lea@mon_mail.fr", "1234", info));
    assertEquals(-4, service.inscription("lea@mail.12", "1234", info));
    assertTrue(fablab.getUtilisateurs().isEmpty());

    String adresse = "lea.m+tp@etu.mon-mail2.fr";
    assertEquals(0, service.inscription(adresse, "1234", info));
    assertTrue(service.connexion(adresse, "1234"));
  }

  /** Vérifie aussi la partie située avant le caractère arobase. */
  @Test
  void testDebutEmail() {
    assertEquals(-4, service.inscription(".lea@mail.fr", "1234", info));
    assertEquals(-4, service.inscription("lea.@mail.fr", "1234", info));
    assertEquals(-4, service.inscription("le..a@mail.fr", "1234", info));
    assertEquals(-4, service.inscription("lea,dupont@mail.fr", "1234", info));
    assertTrue(fablab.getUtilisateurs().isEmpty());
    assertEquals(0, service.inscription("lea_dupont@mail.fr", "1234", info));
  }

  /**
   * Vérifie la connexion, la déconnexion et le refus des mauvaises données.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testConnexionDeconnexion() throws NonConnecteException {
    service.inscription(EMAIL, "1234", info);
    assertFalse(service.connexion("inconnu@mail.fr", "1234"));
    assertFalse(service.connexion(EMAIL, "faux"));
    assertNull(fablab.getUtilisateurConnecte());
    assertTrue(service.connexion(EMAIL, "1234"));
    assertSame(fablab.getUtilisateur(EMAIL), fablab.getUtilisateurConnecte());
    service.deconnexion();
    assertNull(fablab.getUtilisateurConnecte());
    try {
      service.deconnexion();
      fail("deconnexion doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }
  }

  /**
   * Une tentative de connexion refusée conserve la session en cours.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testEchecConnexionPendantSession() throws NonConnecteException {
    final int id = creerTache();
    assertEquals(0, service.inscription("sam@mail.fr", "5678", info));

    assertFalse(service.connexion("sam@mail.fr", "faux"));
    assertSame(fablab.getUtilisateur(EMAIL), fablab.getUtilisateurConnecte());
    Tache cible = service.recupererTache(id);
    assertNotNull(cible);
    assertEquals(EMAIL, cible.getEmailCreateur());
    assertEquals(id, cible.getIdentifiant());
  }

  /**
   * Toutes les opérations personnelles doivent vérifier la session en premier.
   */
  @Test
  void testSansConnexion() {
    verifierTachesSansConnexion();
    verifierReservationSansConnexion();
    verifierListesSansConnexion();
    verifierMessagerieSansConnexion();
  }

  /** Vérifie que la gestion des tâches exige une session. */
  private void verifierTachesSansConnexion() {
    try {
      service.creerTache(null, null);
      fail("creerTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.recupererTache(1);
      fail("recupererTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.annulerTache(1);
      fail("annulerTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.calculerCoutTache(1);
      fail("calculerCoutTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.ajouterImageTache(1, null);
      fail("ajouterImageTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.planifierTache(1, DEBUT, 60);
      fail("planifierTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.validerEtPayerTache(1, 8);
      fail("validerEtPayerTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.recupererTachesUtilisateur(false);
      fail("recupererTachesUtilisateur doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }
  }

  /** Vérifie que les réservations exigent une session. */
  private void verifierReservationSansConnexion() {
    try {
      service.ajouterConsommableAttenduTache(1, fil, 5);
      fail("ajouterConsommableAttenduTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.ajouterConsommableDuStockTache(1, fil, 5);
      fail("ajouterConsommableDuStockTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.verifierTousConsommablesReserves(1);
      fail("verifierTousConsommablesReserves doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }
  }

  /** Vérifie que les listes de besoins et de réservations restent privées. */
  private void verifierListesSansConnexion() {
    try {
      service.listeConsommablesAttendusTache(1);
      fail("listeConsommablesAttendusTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.listeConsommableReservesTache(1);
      fail("listeConsommableReservesTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.consommablesNonReservesTache(1);
      fail("consommablesNonReservesTache doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }
  }

  /** Vérifie que la lecture et l'envoi de messages exigent une session. */
  private void verifierMessagerieSansConnexion() {
    try {
      service.envoyerMessageGestionnaire(null);
      fail("envoyerMessageGestionnaire doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.recupererMessagesLus();
      fail("recupererMessagesLus doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }

    try {
      service.recupererMessagesNonLus();
      fail("recupererMessagesNonLus doit lever NonConnecteException");
    } catch (NonConnecteException e) {
      // Exception attendue.
    }
  }

  /** Vérifie que le catalogue est accessible sans connexion. */
  @Test
  void testCatalogue() {
    assertSame(machine, service.equipementNom("Prusa"));
    assertNull(service.equipementNom("inconnue"));
    assertTrue(service.tousLesEquipements().contains(machine));
    assertTrue(
        service.equipementsCategorie(machine.getCategorie()).contains(machine));
    assertTrue(service.equipementsCategorie(CategorieEquipement.FRAISEUSE_CNC)
        .isEmpty());
    assertTrue(service.tousLesConsommables().contains(fil));
    assertTrue(service.consommablesEquipement(machine).contains(fil));
    assertNull(service.consommablesEquipement(null));
    service.tousLesEquipements().clear();
    assertEquals(1, service.tousLesEquipements().size());
  }

  /**
   * Vérifie l'identifiant, la description facultative et le propriétaire.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testCreerTache() throws NonConnecteException {
    inscrireEtConnecter(EMAIL);
    assertEquals(-1, service.creerTache(null, "Pièce"));
    Equipement autre = new Equipement("Autre", "Laser",
        CategorieEquipement.DECOUPEUSE_LASER, 5);
    assertEquals(-1, service.creerTache(autre, null));
    int id = service.creerTache(machine, null);
    Tache cible = service.recupererTache(id);
    assertNotNull(cible);
    assertNull(cible.getDescription());
    assertEquals(EMAIL, cible.getEmailCreateur());
    assertSame(machine, cible.getEquipement());
    assertTrue(cible.estEnPreparation());
    assertTrue(service.creerTache(machine, "Pièce") > id);
  }

  /**
   * La création doit ignorer les identifiants déjà utilisés dans le fablab.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testIdentifiantsDejaUtilises() throws NonConnecteException {
    inscrireEtConnecter(EMAIL);
    Tache premiere = new Tache(1, EMAIL, machine, "Première");
    Tache deuxieme = new Tache(2, EMAIL, machine, "Deuxième");

    // L'ajout direct au fablab laisse le compteur d'identifiants à 1.
    assertTrue(fablab.ajouterTache(premiere));
    assertTrue(fablab.ajouterTache(deuxieme));

    assertEquals(3, service.creerTache(machine, "Troisième"));
    assertSame(premiere, fablab.getTache(1));
    assertSame(deuxieme, fablab.getTache(2));
    assertEquals("Première", service.recupererTache(1).getDescription());
    assertEquals("Deuxième", service.recupererTache(2).getDescription());
    assertEquals(4, service.creerTache(machine, "Quatrième"));
    assertEquals(4, service.recupererTachesUtilisateur(false).size());
  }

  /**
   * Un second utilisateur ne peut ni consulter ni modifier la tâche du premier.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testTacheAutreUtilisateur() throws NonConnecteException {
    int id = creerTache();
    service.planifierTache(id, DEBUT, 60);
    service.deconnexion();
    inscrireEtConnecter("sam@mail.fr");
    assertNull(service.recupererTache(id));
    assertTrue(service.recupererTachesUtilisateur(false).isEmpty());
    assertEquals(-1, service.planifierTache(id, DEBUT.plusHours(1), 60));
    assertEquals(-1, service.ajouterConsommableAttenduTache(id, fil, 1));
    assertEquals(-1, service.ajouterConsommableDuStockTache(id, fil, 1));
    assertEquals(-1.0, service.calculerCoutTache(id));
    assertEquals(-1, service.validerEtPayerTache(id, 8));
    assertEquals(-1, service.ajouterImageTache(id, "image.png"));
    assertNull(service.listeConsommablesAttendusTache(id));
    assertNull(service.listeConsommableReservesTache(id));
    assertNull(service.consommablesNonReservesTache(id));
    assertFalse(service.verifierTousConsommablesReserves(id));
    assertFalse(service.annulerTache(id));
    assertEquals(DEBUT, fablab.getTache(id).getDebut());
  }

  /**
   * Vérifie le cumul des besoins et les réservations partielles.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testReservationsPartielles() throws NonConnecteException {
    int id = creerTache();
    assertEquals(0, service.ajouterConsommableAttenduTache(id, fil, 200));
    assertEquals(0, service.ajouterConsommableAttenduTache(id, fil, 100));
    assertEquals(300, service.listeConsommablesAttendusTache(id).get(fil));
    assertEquals(0, service.ajouterConsommableDuStockTache(id, fil, 120));
    assertEquals(120, service.listeConsommableReservesTache(id).get(fil));
    assertEquals(180, service.consommablesNonReservesTache(id).get(fil));
    assertFalse(service.verifierTousConsommablesReserves(id));
    assertEquals(-4, service.ajouterConsommableDuStockTache(id, fil, 181));
    assertEquals(0, service.ajouterConsommableDuStockTache(id, fil, 180));
    assertTrue(service.verifierTousConsommablesReserves(id));
    assertTrue(service.consommablesNonReservesTache(id).isEmpty());
    assertEquals(700, fablab.quantiteDisponible(fil));
    assertEquals(1000, fablab.quantiteStock(fil));
  }

  /**
   * Modifier les listes reçues ne doit changer ni la tâche ni le stock.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testCopiesDesQuantites() throws NonConnecteException {
    int id = creerTache();
    assertEquals(0, service.ajouterConsommableAttenduTache(id, fil, 300));
    assertEquals(0, service.ajouterConsommableDuStockTache(id, fil, 100));

    service.listeConsommablesAttendusTache(id).clear();
    service.listeConsommableReservesTache(id).clear();
    service.consommablesNonReservesTache(id).clear();

    assertEquals(300, service.listeConsommablesAttendusTache(id).get(fil));
    assertEquals(100, service.listeConsommableReservesTache(id).get(fil));
    assertEquals(200, service.consommablesNonReservesTache(id).get(fil));
    assertEquals(900, fablab.quantiteDisponible(fil));
  }

  /**
   * Un dépassement de la capacité d'un int préserve le besoin précédent.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testCumulQuantitesTropGrand() throws NonConnecteException {
    int id = creerTache();
    int maximum = Integer.MAX_VALUE;
    assertEquals(0, service.ajouterConsommableAttenduTache(id, fil, maximum));
    assertEquals(-3, service.ajouterConsommableAttenduTache(id, fil, 1));
    assertEquals(maximum, service.listeConsommablesAttendusTache(id).get(fil));
    assertTrue(service.listeConsommableReservesTache(id).isEmpty());
  }

  /**
   * Vérifie les erreurs de type et de quantité.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testConsommablesInvalides() throws NonConnecteException {
    int id = creerTache();
    Consommable abs =
        gestionnaire.creerConsommable("ABS", "Fil", 10, 500, "g", true);
    assertEquals(-2, service.ajouterConsommableAttenduTache(id, abs, 100));
    assertEquals(-2, service.ajouterConsommableDuStockTache(id, abs, 100));
    assertEquals(-2, service.ajouterConsommableAttenduTache(id, null, 100));
    assertEquals(-3, service.ajouterConsommableAttenduTache(id, fil, 0));
    assertEquals(-3, service.ajouterConsommableDuStockTache(id, fil, -1));
    assertEquals(-4, service.ajouterConsommableDuStockTache(id, fil, 100));
    assertTrue(service.listeConsommablesAttendusTache(id).isEmpty());
  }

  /**
   * Un consommable non sécable ne peut être demandé ou réservé en partie.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testConsommableNonSecable() throws NonConnecteException {
    int id = creerTache();
    Consommable plaque = gestionnaire.creerConsommable("Plaque", "Support", 5,
        100, "cm2", false);
    gestionnaire.ajouterConsommableAutorise(machine, plaque);
    gestionnaire.commanderExemplairesConsommable(plaque, 2);
    assertEquals(-3, service.ajouterConsommableAttenduTache(id, plaque, 50));
    assertEquals(0, service.ajouterConsommableAttenduTache(id, plaque, 200));
    assertEquals(-3, service.ajouterConsommableDuStockTache(id, plaque, 10));
    assertEquals(0, service.ajouterConsommableDuStockTache(id, plaque, 200));
    service.planifierTache(id, DEBUT, 60);
    assertEquals(14.0, service.calculerCoutTache(id));
  }

  /**
   * Une réservation est prise en compte pour tous les utilisateurs.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testStockPartage() throws NonConnecteException {
    int premier = creerTache();
    service.ajouterConsommableAttenduTache(premier, fil, 800);
    service.ajouterConsommableDuStockTache(premier, fil, 800);
    service.deconnexion();
    inscrireEtConnecter("sam@mail.fr");
    int second = service.creerTache(machine, "Autre pièce");
    service.ajouterConsommableAttenduTache(second, fil, 300);
    assertEquals(-3, service.ajouterConsommableDuStockTache(second, fil, 300));
    assertEquals(0, service.ajouterConsommableDuStockTache(second, fil, 200));
    assertEquals(0, fablab.quantiteDisponible(fil));
  }

  /**
   * Vérifie les codes d'erreur du planning et la limite de 30 minutes.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testPlanifierTacheInvalide() throws NonConnecteException {
    int id = creerTache();
    assertEquals(-1, service.planifierTache(999, DEBUT, 60));
    assertEquals(-3, service.planifierTache(id, null, 60));
    assertEquals(-3, service.planifierTache(id, DEBUT.minusDays(3), 60));
    assertEquals(-3, service.planifierTache(id, DEBUT.plusDays(5), 60));
    assertEquals(-4, service.planifierTache(id, LUNDI.atTime(8, 59), 60));
    assertEquals(-4, service.planifierTache(id, LUNDI.atTime(17, 1), 60));
    assertEquals(-5, service.planifierTache(id, DEBUT, 30));
    assertNull(service.recupererTache(id).getDebut());
    assertEquals(0, service.planifierTache(id, DEBUT, 31));
  }

  /**
   * Un début imprécis ne doit ni réserver la machine ni déplacer une tâche.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testPlanningAlaMinute() throws NonConnecteException {
    int id = creerTache();
    assertEquals(-3, service.planifierTache(id, DEBUT.plusSeconds(30), 60));
    assertNull(service.recupererTache(id).getDebut());

    assertEquals(0, service.planifierTache(id, DEBUT, 60));
    assertEquals(-3, service.planifierTache(id, DEBUT.plusNanos(1), 90));
    assertEquals(DEBUT, service.recupererTache(id).getDebut());
    assertEquals(60, service.recupererTache(id).getDuree());

    Map<LocalDateTime, Integer> libres =
        service.disponibiliteEquipement(machine, LUNDI, LUNDI);
    assertEquals(60, libres.get(LUNDI.atTime(9, 0)));
    assertEquals(420, libres.get(LUNDI.atTime(11, 0)));
    assertEquals(2, libres.size());
  }

  /**
   * Vérifie le report, le chevauchement et les créneaux contigus.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testReplanification() throws NonConnecteException {
    int premier = creerTache();
    int second = service.creerTache(machine, "Autre");
    assertEquals(0, service.planifierTache(premier, DEBUT, 60));
    assertEquals(0, service.planifierTache(premier, DEBUT.plusMinutes(15), 60));
    assertEquals(-2, service.planifierTache(second, DEBUT.plusHours(1), 60));
    assertEquals(0, service.planifierTache(second, DEBUT.plusMinutes(75), 60));
    assertEquals(-2,
        service.planifierTache(premier, DEBUT.plusMinutes(20), 60));
    assertEquals(DEBUT.plusMinutes(15),
        service.recupererTache(premier).getDebut());
  }

  /**
   * Vérifie le partage du planning entre comptes et entre les deux façades.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testPlanningPartage() throws NonConnecteException {
    int id = creerTache();
    service.planifierTache(id, DEBUT, 60);
    service.deconnexion();
    Map<LocalDateTime, Integer> libres =
        service.disponibiliteEquipement(machine, LUNDI, LUNDI);
    assertEquals(60, libres.get(LUNDI.atTime(9, 0)));
    assertEquals(420, libres.get(LUNDI.atTime(11, 0)));
    assertEquals(gestionnaire.disponibiliteEquipement(machine, LUNDI, LUNDI),
        libres);
    assertEquals(60,
        service.indisponibiliteEquipement(machine, LUNDI, LUNDI).get(DEBUT));
    assertNull(service.disponibiliteEquipement(null, LUNDI, LUNDI));
    inscrireEtConnecter("sam@mail.fr");
    int autre = service.creerTache(machine, "Test");
    assertEquals(-2, service.planifierTache(autre, DEBUT, 60));
  }

  /** Distingue une période invalide d'un week-end sans créneau ouvré. */
  @Test
  void testPeriodesDuPlanning() {
    LocalDate samedi = LUNDI.plusDays(5);
    LocalDate dimanche = LUNDI.plusDays(6);

    assertNull(service.disponibiliteEquipement(machine, dimanche, samedi));
    assertNull(service.indisponibiliteEquipement(machine, dimanche, samedi));
    assertNull(service.disponibiliteEquipement(machine, null, LUNDI));
    assertNull(service.indisponibiliteEquipement(machine, LUNDI, null));

    assertTrue(
        service.disponibiliteEquipement(machine, samedi, dimanche).isEmpty());
    assertTrue(
        service.indisponibiliteEquipement(machine, samedi, dimanche).isEmpty());
  }

  /**
   * Une réservation de 9 h à 18 h occupe les 540 minutes du jour ouvré.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testJourneeComplete() throws NonConnecteException {
    int id = creerTache();
    LocalDateTime ouverture = LUNDI.atTime(9, 0);
    assertEquals(0, service.planifierTache(id, ouverture, 540));
    assertTrue(
        service.disponibiliteEquipement(machine, LUNDI, LUNDI).isEmpty());
    Map<LocalDateTime, Integer> occupes =
        service.indisponibiliteEquipement(machine, LUNDI, LUNDI);
    assertEquals(1, occupes.size());
    assertEquals(540, occupes.get(ouverture));

    // Une minute de plus dépasserait la fermeture. Le créneau reste intact.
    assertEquals(-4, service.planifierTache(id, ouverture, 541));
    assertEquals(540, service.recupererTache(id).getDuree());
    assertEquals(ouverture, service.recupererTache(id).getDebut());
  }

  /**
   * Le même horaire peut être utilisé sur une autre machine.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testDeuxEquipements() throws NonConnecteException {
    int premier = creerTache();
    Equipement laser = gestionnaire.creerEquipement("Laser", "Découpe",
        CategorieEquipement.DECOUPEUSE_LASER, 10);
    int second = service.creerTache(laser, "Découpe");
    assertEquals(0, service.planifierTache(premier, LUNDI.atTime(9, 0), 540));
    assertEquals(0, service.planifierTache(second, DEBUT, 60));
  }

  /**
   * L'annulation rend le créneau et le stock disponibles sans ajouter de stock.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testAnnulerTache() throws NonConnecteException {
    int id = creerTache();
    service.planifierTache(id, DEBUT, 60);
    service.ajouterConsommableAttenduTache(id, fil, 600);
    service.ajouterConsommableDuStockTache(id, fil, 600);
    assertEquals(400, fablab.quantiteDisponible(fil));
    assertTrue(service.annulerTache(id));
    assertFalse(service.annulerTache(id));
    assertNull(fablab.getTache(id));
    assertEquals(1000, fablab.quantiteStock(fil));
    assertEquals(1000, fablab.quantiteDisponible(fil));
    assertTrue(gestionnaire.indisponibiliteEquipement(machine, LUNDI, LUNDI)
        .isEmpty());
  }

  /**
   * Vérifie le prix avant réservation et l'arrondi au centime supérieur.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testCalculerCoutTache() throws NonConnecteException {
    int id = creerTache();
    assertEquals(-1.0, service.calculerCoutTache(id));
    service.planifierTache(id, DEBUT, 61);
    service.ajouterConsommableAttenduTache(id, fil, 100);
    // 8 * (61 - 30) / 60 + 12 * 100 / 500 = 6,5333... euros.
    assertEquals(6.54, service.calculerCoutTache(id));
    service.ajouterConsommableDuStockTache(id, fil, 100);
    assertEquals(6.54, service.calculerCoutTache(id));
  }

  /**
   * Les tiers exacts s'additionnent avant l'arrondi, sans centime en trop.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testArrondiSurLeTotal() throws NonConnecteException {
    int id = creerTache();
    Consommable type =
        gestionnaire.creerConsommable("Test", "Test", 1, 3, "g", true);
    gestionnaire.ajouterConsommableAutorise(machine, type);
    service.ajouterConsommableAttenduTache(id, type, 1);
    service.planifierTache(id, DEBUT, 35);
    // 8 * (35 - 30) / 60 + 1 / 3 = 1 exactement.
    assertEquals(1.0, service.calculerCoutTache(id));
  }

  /**
   * Le calcul de 0,10 € + 0,20 € ne doit pas ajouter un centime.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testPrecisionDuCout() throws NonConnecteException {
    inscrireEtConnecter(EMAIL);
    Equipement laser = gestionnaire.creerEquipement("Laser", "Découpe",
        CategorieEquipement.DECOUPEUSE_LASER, 0.10);
    Consommable feuille = gestionnaire.creerConsommable("Feuille", "Papier",
        0.20, 1, "feuille", false);
    assertTrue(gestionnaire.ajouterConsommableAutorise(laser, feuille));
    int id = service.creerTache(laser, "Découpe de papier");
    // Sur 90 minutes réservées, 60 minutes sont facturées.
    assertEquals(0, service.planifierTache(id, DEBUT, 90));
    assertEquals(0, service.ajouterConsommableAttenduTache(id, feuille, 1));
    assertEquals(0.30, service.calculerCoutTache(id));
  }

  /**
   * Une vraie fraction de centime doit être arrondie vers le haut.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testFractionDeCentime() throws NonConnecteException {
    int id = creerTache();
    Consommable poudre = gestionnaire.creerConsommable("Poudre", "Pigment",
        0.01, 500, "g", true);
    assertTrue(gestionnaire.ajouterConsommableAutorise(machine, poudre));
    assertEquals(0, service.planifierTache(id, DEBUT, 60));
    assertEquals(0, service.ajouterConsommableAttenduTache(id, poudre, 1));

    // 4 € pour la machine et 0,01 / 500 € pour un gramme de poudre.
    assertEquals(4.01, service.calculerCoutTache(id));
  }

  /**
   * Le calcul 0,10 + 0,20 doit régler une tâche de 0,30 euro.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testPaiementAvecErreurDePrecision() throws NonConnecteException {
    inscrireEtConnecter(EMAIL);
    Equipement laser = gestionnaire.creerEquipement("Laser", "Découpe",
        CategorieEquipement.DECOUPEUSE_LASER, 0.30);
    int id = service.creerTache(laser, "Découpe");
    // Sur 90 minutes réservées, 60 minutes sont facturées.
    assertEquals(0, service.planifierTache(id, DEBUT, 90));
    assertEquals(0.30, service.calculerCoutTache(id));
    assertEquals(0, service.validerEtPayerTache(id, 0.10 + 0.20));

    // On enregistre le montant du devis, sans l'écart de calcul.
    assertEquals(0.30, service.recupererTache(id).getPrixPaye());
  }

  /**
   * Une différence réelle, même inférieure au centime, reste refusée.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testPaiementMontantDifferent() throws NonConnecteException {
    int id = creerTache();
    assertEquals(0, service.planifierTache(id, DEBUT, 60));
    assertEquals(-2, service.validerEtPayerTache(id, 3.999));
    assertEquals(-2, service.validerEtPayerTache(id, 4.001));
    assertFalse(service.recupererTache(id).isPayee());
    assertEquals(0, service.validerEtPayerTache(id, 4.0));
  }

  /**
   * Une tâche incomplète ou un montant incorrect ne déclenche aucun paiement.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testPaiementRefuse() throws NonConnecteException {
    int id = creerTache();
    assertEquals(-1, service.validerEtPayerTache(id, 8));
    service.planifierTache(id, DEBUT, 60);
    service.ajouterConsommableAttenduTache(id, fil, 100);
    assertEquals(-1, service.validerEtPayerTache(id, 6.40));
    service.ajouterConsommableDuStockTache(id, fil, 100);
    assertEquals(-2, service.validerEtPayerTache(id, 6.39));
    assertEquals(-2, service.validerEtPayerTache(id, Double.NaN));
    assertEquals(-2, service.validerEtPayerTache(id, Double.POSITIVE_INFINITY));
    assertEquals(-2, service.validerEtPayerTache(id, Double.NEGATIVE_INFINITY));
    assertFalse(service.recupererTache(id).isPayee());
    gestionnaire.changerDateHeure(DEBUT.plusMinutes(1));
    assertEquals(-1, service.validerEtPayerTache(id, 6.40));
    assertFalse(service.recupererTache(id).isPayee());
  }

  /**
   * Vérifie le verrouillage de la préparation après paiement.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testTachePayee() throws NonConnecteException {
    int id = creerTache();
    service.planifierTache(id, DEBUT, 60);
    assertEquals(0, service.validerEtPayerTache(id, 4));
    assertTrue(service.recupererTache(id).estValidee());
    assertEquals(4.0, service.recupererTache(id).getPrixPaye());
    assertEquals(-1, service.validerEtPayerTache(id, 4));
    assertEquals(-1, service.planifierTache(id, DEBUT.plusHours(1), 60));
    assertEquals(-1, service.ajouterConsommableAttenduTache(id, fil, 10));
    assertEquals(-1, service.ajouterConsommableDuStockTache(id, fil, 10));
    assertFalse(service.verifierTousConsommablesReserves(id));
    assertFalse(service.annulerTache(id));
  }

  /**
   * Une référence conservée avant le paiement ne permet pas de modifier ensuite
   * le créneau ou le prix payé.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testModificationDirecteApresPaiement() throws NonConnecteException {
    int id = creerTache();
    Tache copie = service.recupererTache(id);
    assertNotSame(fablab.getTache(id), copie);
    assertEquals(0, service.planifierTache(id, DEBUT, 60));
    assertEquals(0, service.validerEtPayerTache(id, 4.0));

    // Seule la copie est modifiée par les appels directs.
    assertTrue(copie.estEnPreparation());
    copie.planifier(DEBUT.plusHours(2), 120);
    copie.valider(16.0);
    assertEquals(16.0, copie.getPrixPaye());

    Tache enregistree = fablab.getTache(id);
    assertEquals(DEBUT, enregistree.getDebut());
    assertEquals(60, enregistree.getDuree());
    assertTrue(enregistree.estValidee());
    assertEquals(4.0, enregistree.getPrixPaye());
    assertEquals(4.0, service.calculerCoutTache(id));
  }

  /**
   * Après paiement, les quantités de la tâche et le stock restent cohérents.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testQuantitesBloqueesApresPaiement() throws NonConnecteException {
    int id = creerTache();
    assertEquals(0, service.ajouterConsommableAttenduTache(id, fil, 100));
    assertEquals(0, service.ajouterConsommableDuStockTache(id, fil, 100));
    assertEquals(0, service.planifierTache(id, DEBUT, 60));
    assertEquals(0, service.validerEtPayerTache(id, 6.40));

    Tache copie = service.recupererTache(id);
    assertEquals(100, copie.getConsommablesAttendus().get(fil));
    assertEquals(100, copie.getConsommablesReserves().get(fil));
    copie.ajouterConsommableAttendu(fil, 50);
    copie.ajouterConsommableReserve(fil, 50);
    copie.retirerConsommableReserve(fil, 20);
    assertEquals(150, copie.getConsommablesAttendus().get(fil));
    assertEquals(130, copie.getConsommablesReserves().get(fil));

    assertEquals(100, service.listeConsommablesAttendusTache(id).get(fil));
    assertEquals(100, service.listeConsommableReservesTache(id).get(fil));
    assertEquals(900, fablab.quantiteDisponible(fil));
    assertEquals(6.40, service.calculerCoutTache(id));
  }

  /**
   * Modifier une tâche depuis la liste ne doit pas simuler un paiement ou une
   * exécution dans le fablab.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testCopieDansListeTaches() throws NonConnecteException {
    int id = creerTache();
    assertEquals(0, service.planifierTache(id, DEBUT, 60));
    assertEquals(1, service.recupererTachesUtilisateur(false).size());

    for (Tache copie : service.recupererTachesUtilisateur(false)) {
      assertNotSame(fablab.getTache(id), copie);
      assertTrue(copie.estPlanifiee());
      assertEquals(DEBUT, copie.getDebut());
      copie.valider(0);
      copie.executer();
      copie.setImage("autre.png");
    }

    Tache enregistree = fablab.getTache(id);
    assertTrue(enregistree.estPlanifiee());
    assertFalse(enregistree.isPayee());
    assertNull(enregistree.getImage());
    assertTrue(service.recupererTachesUtilisateur(true).isEmpty());
    assertEquals(-2, gestionnaire.executerTache(id));
  }

  /**
   * La copie d'une tâche exécutée conserve les données de son historique.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testCopieTacheExecutee() throws NonConnecteException {
    int id = creerTache();
    assertEquals(0, service.planifierTache(id, DEBUT, 60));
    assertEquals(0, service.validerEtPayerTache(id, 4.0));
    gestionnaire.changerDateHeure(DEBUT);
    assertEquals(0, gestionnaire.executerTache(id));
    assertEquals(1, service.recupererTachesUtilisateur(true).size());

    for (Tache copie : service.recupererTachesUtilisateur(true)) {
      assertEquals(id, copie.getIdentifiant());
      assertTrue(copie.estExecutee());
      assertTrue(copie.isPayee());
      assertEquals(4.0, copie.getPrixPaye());
      assertEquals(DEBUT, copie.getDebut());
      assertEquals(60, copie.getDuree());
      copie.planifier(DEBUT.plusDays(1), 120);
    }

    Tache relue = service.recupererTache(id);
    assertTrue(relue.estExecutee());
    assertEquals(DEBUT, relue.getDebut());
    assertEquals(60, relue.getDuree());
    assertEquals(-3, gestionnaire.executerTache(id));
  }

  /**
   * Vérifie tout le parcours jusqu'au retrait physique et à la notification.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testExecutionParLeGestionnaire() throws NonConnecteException {
    int id = creerTache();
    service.ajouterConsommableAttenduTache(id, fil, 600);
    service.ajouterConsommableDuStockTache(id, fil, 600);
    service.planifierTache(id, DEBUT, 90);
    assertEquals(22.40, service.calculerCoutTache(id));
    assertEquals(0, service.validerEtPayerTache(id, 22.40));
    assertEquals(1000, fablab.quantiteStock(fil));
    assertEquals(Arrays.asList(400), gestionnaire.quantitesConsommable(fil));
    assertEquals(1, service.recupererTachesUtilisateur(false).size());
    gestionnaire.changerDateHeure(DEBUT);
    assertEquals(0, gestionnaire.executerTache(id));
    assertEquals(400, fablab.quantiteStock(fil));
    assertEquals(400, fablab.quantiteDisponible(fil));
    assertTrue(service.recupererTachesUtilisateur(false).isEmpty());
    assertTrue(service.recupererTachesUtilisateur(true)
        .contains(service.recupererTache(id)));
    assertFalse(service.annulerTache(id));
    assertEquals(1, service.recupererMessagesNonLus().size());
  }

  /**
   * Distingue les erreurs de lecture des fichiers qui ne sont pas des images.
   *
   * @param dossier le dossier temporaire créé par JUnit pour ce test
   * @throws Exception en cas d'erreur de fichier ou de session
   */
  @Test
  void testImageInvalide(@TempDir Path dossier) throws Exception {
    int id = creerTache();
    Path faux = dossier.resolve("faux.png");
    Files.write(faux, new byte[] {1, 2, 3});
    assertEquals(-1, service.ajouterImageTache(999, faux.toString()));
    assertEquals(-2, service.ajouterImageTache(id, null));
    assertEquals(-2, service.ajouterImageTache(id,
        dossier.resolve("absent.png").toString()));
    assertEquals(-3, service.ajouterImageTache(id, faux.toString()));
    assertNull(service.recupererTache(id).getImage());
  }

  /**
   * Une image invalide ne doit pas effacer l'image déjà enregistrée.
   *
   * @param dossier le dossier temporaire créé par JUnit pour ce test
   * @throws Exception en cas d'erreur de fichier ou de session
   */
  @Test
  void testRemplacementImageRefuse(@TempDir Path dossier) throws Exception {
    int id = creerTache();
    Path valide = dossier.resolve("piece.png");
    Path invalide = dossier.resolve("autre.png");
    BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
    assertTrue(ImageIO.write(image, "png", valide.toFile()));
    Files.write(invalide, new byte[] {1, 2, 3});

    assertEquals(0, service.ajouterImageTache(id, valide.toString()));
    assertEquals(-3, service.ajouterImageTache(id, invalide.toString()));
    assertEquals(valide.toString(), service.recupererTache(id).getImage());
  }

  /**
   * Vérifie que le créateur peut remplacer son image même après exécution.
   *
   * @param dossier le dossier temporaire créé par JUnit pour ce test
   * @throws Exception en cas d'erreur de fichier ou de session
   */
  @Test
  void testImageApresExecution(@TempDir Path dossier) throws Exception {
    int id = creerTache();
    Path avant = dossier.resolve("avant.png");
    Path apres = dossier.resolve("apres.png");
    BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
    ImageIO.write(image, "png", avant.toFile());
    ImageIO.write(image, "png", apres.toFile());
    assertEquals(0, service.ajouterImageTache(id, avant.toString()));
    service.planifierTache(id, DEBUT, 60);
    assertEquals(0, service.validerEtPayerTache(id, 4.0));
    gestionnaire.changerDateHeure(DEBUT);
    assertEquals(0, gestionnaire.executerTache(id));
    assertEquals(0, service.ajouterImageTache(id, apres.toString()));
    assertEquals(apres.toString(), service.recupererTache(id).getImage());
  }

  /**
   * Vérifie les deux sens de communication et le statut des messages.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testMessagerie() throws NonConnecteException {
    inscrireEtConnecter(EMAIL);
    service.envoyerMessageGestionnaire(null);
    assertTrue(gestionnaire.recupererMessagesNonLus().isEmpty());
    service.envoyerMessageGestionnaire("Bonjour");
    List<Message> recus = gestionnaire.recupererMessagesNonLus();
    assertEquals(1, recus.size());
    assertEquals(EMAIL, recus.get(0).getExpediteur());
    assertEquals("Bonjour", recus.get(0).getContenu());
    gestionnaire.envoyerMessage("Réponse", EMAIL);
    assertTrue(service.recupererMessagesLus().isEmpty());
    List<Message> reponses = service.recupererMessagesNonLus();
    assertEquals(1, reponses.size());
    assertTrue(reponses.get(0).isLu());
    assertEquals("Réponse", reponses.get(0).getContenu());
    assertTrue(service.recupererMessagesNonLus().isEmpty());
    assertEquals(reponses, service.recupererMessagesLus());
    service.deconnexion();
    inscrireEtConnecter("sam@mail.fr");
    assertTrue(service.recupererMessagesLus().isEmpty());
  }
}
