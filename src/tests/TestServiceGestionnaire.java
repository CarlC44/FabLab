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
import fablab.Gestionnaire;
import fablab.InformationPersonnelle;
import fablab.Message;
import fablab.NonConnecteException;
import fablab.ServiceGestionnaire;
import fablab.ServiceUtilisateur;
import fablab.Tache;
import fablab.Utilisateur;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests JUnit de la classe {@link ServiceGestionnaire}.
 *
 * @see fablab.ServiceGestionnaire
 * @see fablab.InterGestionnaire
 */
class TestServiceGestionnaire {

  /** Lundi de référence pour les tests du planning. */
  private static final LocalDate LUNDI = LocalDate.of(2027, 1, 4);

  /** Heure de début utilisée pour les tests d'exécution. */
  private static final LocalDateTime DEBUT = LUNDI.atTime(10, 0);

  /** Fablab partagé avec le service du gestionnaire. */
  private Fablab fablab;

  /** Service à tester. */
  private ServiceGestionnaire service;

  /** Imprimante enregistrée dans le fablab. */
  private Equipement equipement;

  /** Filament vendu par bobines de 500 g, initialement sans stock. */
  private Consommable consommable;

  /** Utilisateur inscrit qui crée les tâches. */
  private Utilisateur utilisateur;

  /**
   * Crée un nouveau fablab avant chaque test pour isoler les scénarios.
   */
  @BeforeEach
  void setUp() {
    fablab = new Fablab();
    service = new ServiceGestionnaire(fablab);
    equipement = new Equipement("Prusa", "Imprimante",
        CategorieEquipement.IMPRIMANTE_FILAMENT, 8.0);
    consommable = new Consommable("PLA", "Filament", 12.0, 500, "g", true);
    utilisateur = new Utilisateur("lea@mail.fr", "1234",
        new InformationPersonnelle("Martin", "Léa"));
    fablab.ajouterEquipement(equipement);
    fablab.ajouterConsommable(consommable);
    fablab.ajouterUtilisateur(utilisateur);
    fablab.setDateCourante(DEBUT);
  }

  /** Inscrit un second utilisateur pour les tests à plusieurs destinataires. */
  private Utilisateur ajouterUtilisateur() {
    Utilisateur autre = new Utilisateur("sam@mail.fr", "1234",
        new InformationPersonnelle("Roy", "Sam"));
    fablab.ajouterUtilisateur(autre);
    return autre;
  }

  /** Ajoute une tâche en préparation et la renvoie. */
  private Tache ajouterTache(Utilisateur createur, Equipement machine) {
    Tache tache = new Tache(fablab.creerIdentifiantTache(), createur.getEmail(),
        machine, "Pièce");
    fablab.ajouterTache(tache);
    return tache;
  }

  /** Ajoute une tâche planifiée sur l'imprimante. */
  private Tache planifierTache(LocalDateTime debut, int duree) {
    Tache tache = ajouterTache(utilisateur, equipement);
    tache.planifier(debut, duree);
    return tache;
  }

  /** Prépare une tâche payée d'une heure sans consommable requis. */
  private Tache ajouterTacheValidee() {
    Tache tache = planifierTache(DEBUT, 60);
    tache.valider(8.0);
    return tache;
  }

  /**
   * Vérifie que le service et le fablab partagent les mêmes données.
   */
  @Test
  void testCreerEquipement() {
    Equipement laser = service.creerEquipement("Laser", "Découpe",
        CategorieEquipement.DECOUPEUSE_LASER, 15.0);
    assertNotNull(laser);
    assertSame(laser, fablab.getEquipement("Laser"));
    assertSame(laser, service.equipementNom("Laser"));
    assertEquals(15.0, laser.getPrixHoraire());
    assertEquals(2, service.tousLesEquipements().size());
  }

  /** Vérifie qu'un doublon ne remplace pas l'équipement d'origine. */
  @Test
  void testCreerEquipementDoublon() {
    assertNull(service.creerEquipement("Prusa", "Autre",
        CategorieEquipement.FRAISEUSE_CNC, 10.0));
    assertSame(equipement, service.equipementNom("Prusa"));
    assertEquals(1, service.tousLesEquipements().size());
  }

  /** Vérifie le refus des données invalides à la création. */
  @Test
  void testCreerEquipementInvalide() {
    CategorieEquipement categorie = CategorieEquipement.FRAISEUSE_CNC;
    assertNull(service.creerEquipement("  ", "Machine", categorie, 5));
    assertNull(service.creerEquipement("A", null, categorie, 5));
    assertNull(service.creerEquipement("B", "Machine", null, 5));
    assertNull(service.creerEquipement("C", "Machine", categorie, -1));
    assertNull(service.creerEquipement("D", "Machine", categorie, Double.NaN));
    assertNull(service.equipementNom("Inconnu"));
    assertEquals(1, service.tousLesEquipements().size());
  }

  /** Vérifie le filtrage par catégorie et la copie du catalogue. */
  @Test
  void testEquipementsCategorie() {
    service.creerEquipement("Laser", "Découpe",
        CategorieEquipement.DECOUPEUSE_LASER, 12);
    Set<Equipement> resultat =
        service.equipementsCategorie(CategorieEquipement.IMPRIMANTE_FILAMENT);
    assertEquals(1, resultat.size());
    assertTrue(resultat.contains(equipement));
    assertTrue(service.equipementsCategorie(CategorieEquipement.FRAISEUSE_CNC)
        .isEmpty());
    service.tousLesEquipements().clear();
    assertEquals(2, service.tousLesEquipements().size());
  }

  /** Vérifie l'ajout d'une vraie image créée dans un dossier temporaire. */
  @Test
  void testAjouterPhotoEquipement(@TempDir Path dossier) throws IOException {
    Path photo = dossier.resolve("prusa.png");
    BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
    ImageIO.write(image, "png", photo.toFile());
    assertTrue(service.ajouterPhotoEquipement(equipement, photo.toString()));
    assertEquals(photo.toString(), equipement.getPhoto());
    assertFalse(service.ajouterPhotoEquipement(null, photo.toString()));
  }

  /** Vérifie qu'un faux PNG ou un fichier absent ne remplace pas la photo. */
  @Test
  void testAjouterPhotoInvalide(@TempDir Path dossier) throws IOException {
    equipement.setPhoto("ancienne.png");
    Path faux = dossier.resolve("faux.png");
    Files.write(faux, new byte[] {1, 2, 3});
    assertFalse(service.ajouterPhotoEquipement(equipement, faux.toString()));
    assertFalse(service.ajouterPhotoEquipement(equipement, null));
    assertFalse(service.ajouterPhotoEquipement(equipement,
        dossier.resolve("absent.png").toString()));
    assertEquals("ancienne.png", equipement.getPhoto());
  }

  /** Vérifie qu'un nouveau consommable n'a pas encore d'exemplaires. */
  @Test
  void testCreerConsommable() {
    Consommable bois =
        service.creerConsommable("Bois", "Panneau", 5.0, 1, "pièce", false);
    assertNotNull(bois);
    assertSame(bois, fablab.getConsommable("Bois"));
    assertFalse(bois.isSecable());
    assertTrue(service.recupererTousConsommables().contains(bois));
    assertTrue(service.quantitesConsommable(bois).isEmpty());
  }

  /** Vérifie le refus d'un doublon et des paramètres incorrects. */
  @Test
  void testCreerConsommableInvalide() {
    assertNull(service.creerConsommable("PLA", "Autre", 5, 10, "g", true));
    assertNull(service.creerConsommable(null, "Fil", 5, 10, "g", true));
    assertNull(service.creerConsommable("A", "Fil", -1, 10, "g", true));
    assertNull(service.creerConsommable("B", "Fil", 5, 0, "g", true));
    assertNull(service.creerConsommable("C", "Fil", 5, 10, " ", true));
    assertNull(service.creerConsommable("D", "Fil", Double.POSITIVE_INFINITY,
        10, "g", true));
    assertEquals(1, service.recupererTousConsommables().size());
    assertSame(consommable, fablab.getConsommable("PLA"));
  }

  /** Vérifie qu'autoriser deux fois le même type ne crée pas de doublon. */
  @Test
  void testAjouterConsommableAutorise() {
    assertTrue(service.ajouterConsommableAutorise(equipement, consommable));
    assertTrue(service.ajouterConsommableAutorise(equipement, consommable));
    Set<Consommable> types =
        service.recupererConsommablesEquipement(equipement);
    assertEquals(1, types.size());
    assertTrue(types.contains(consommable));
  }

  /** Vérifie le refus d'un équipement ou d'un consommable inconnu. */
  @Test
  void testAutorisationInvalide() {
    Equipement autre = new Equipement("Autre", "Laser",
        CategorieEquipement.DECOUPEUSE_LASER, 5);
    Consommable inconnu = new Consommable("ABS", "Fil", 12, 500, "g", true);
    assertFalse(service.ajouterConsommableAutorise(autre, consommable));
    assertFalse(service.ajouterConsommableAutorise(equipement, inconnu));
    assertFalse(service.ajouterConsommableAutorise(equipement, null));
    assertNull(service.recupererConsommablesEquipement(autre));
    assertTrue(service.recupererConsommablesEquipement(equipement).isEmpty());
  }

  /** Vérifie les quantités de deux bobines commandées. */
  @Test
  void testCommanderExemplairesConsommable() {
    assertTrue(service.commanderExemplairesConsommable(consommable, 2));
    List<Integer> quantites = service.quantitesConsommable(consommable);
    assertEquals(2, quantites.size());
    assertEquals(500, quantites.get(0));
    assertEquals(500, quantites.get(1));
    assertEquals(1000, fablab.quantiteStock(consommable));
  }

  /** Vérifie que la commande utilise les données du type enregistré. */
  @Test
  void testCommanderConsommableDeMemeNom() {
    Consommable copie = new Consommable("PLA", "Autre", 1, 999, "g", true);
    assertTrue(service.commanderExemplairesConsommable(copie, 1));
    assertEquals(500, fablab.quantiteStock(consommable));
  }

  /** Vérifie que les commandes invalides laissent le stock vide. */
  @Test
  void testCommandeInvalide() {
    Consommable inconnu = new Consommable("ABS", "Fil", 12, 500, "g", true);
    assertFalse(service.commanderExemplairesConsommable(inconnu, 1));
    assertFalse(service.commanderExemplairesConsommable(null, 1));
    assertFalse(service.commanderExemplairesConsommable(consommable, 0));
    assertFalse(service.commanderExemplairesConsommable(consommable, -1));
    assertNull(service.quantitesConsommable(inconnu));
    assertTrue(service.quantitesConsommable(consommable).isEmpty());
  }

  /** Vérifie que l'inventaire déduit les réservations sur plusieurs bobines. */
  @Test
  void testInventaireTousConsommables() {
    final Consommable bois =
        service.creerConsommable("Bois", "Panneau", 4, 1, "pièce", false);
    fablab.ajouterExemplaires(consommable, 2);
    Tache tache = ajouterTache(utilisateur, equipement);
    tache.ajouterConsommableAttendu(consommable, 600);
    tache.ajouterConsommableReserve(consommable, 600);
    Map<Consommable, List<Integer>> inventaire =
        service.inventaireTousConsommables();
    assertEquals(2, inventaire.size());
    List<Integer> quantites = inventaire.get(consommable);
    assertEquals(1, quantites.size());
    assertEquals(400, quantites.get(0));
    assertTrue(inventaire.get(bois).isEmpty());
    assertEquals(1000, fablab.quantiteStock(consommable));
  }

  /** Vérifie le choix entre toutes les tâches et celles d'un utilisateur. */
  @Test
  void testRecupererToutesTaches() {
    Utilisateur autre = ajouterUtilisateur();
    final Tache premiere = ajouterTache(utilisateur, equipement);
    ajouterTache(autre, equipement);
    assertEquals(2, service.recupererToutesTaches(null).size());
    assertEquals(2, service.recupererToutesTaches("").size());
    Set<Tache> resultat = service.recupererToutesTaches(utilisateur.getEmail());
    assertEquals(1, resultat.size());
    assertTrue(resultat.contains(premiere));
    assertNull(service.recupererToutesTaches("inconnu@mail.fr"));
  }

  /** Vérifie les deux bornes incluses et l'exclusion des tâches sans date. */
  @Test
  void testRecupererToutesTachesPeriode() {
    ajouterTache(utilisateur, equipement);
    planifierTache(DEBUT.minusHours(1), 60);
    Tache premiere = planifierTache(DEBUT, 60);
    final Tache derniere = planifierTache(DEBUT.plusHours(2), 60);
    planifierTache(DEBUT.plusHours(3), 60);
    Set<Tache> resultat =
        service.recupererToutesTachesPeriode(null, DEBUT, DEBUT.plusHours(2));
    assertEquals(2, resultat.size());
    assertTrue(resultat.contains(premiere));
    assertTrue(resultat.contains(derniere));
    assertEquals(5, fablab.getTaches().size());
  }

  /** Vérifie les périodes invalides et l'utilisateur inconnu. */
  @Test
  void testPeriodeTachesInvalide() {
    assertNull(service.recupererToutesTachesPeriode(null, null, DEBUT));
    assertNull(service.recupererToutesTachesPeriode(null, DEBUT, null));
    assertNull(
        service.recupererToutesTachesPeriode(null, DEBUT, DEBUT.minusDays(1)));
    assertNull(service.recupererToutesTachesPeriode("inconnu@mail.fr", DEBUT,
        DEBUT.plusHours(1)));
  }

  /**
   * Vérifie que le filtre préparation ne retient que les tâches non planifiées.
   */
  @Test
  void testFiltrePreparation() {
    Tache preparation = ajouterTache(utilisateur, equipement);
    planifierTache(DEBUT, 60);
    Set<Tache> resultat =
        service.recupererFiltresTache(null, true, false, false, false);
    assertEquals(1, resultat.size());
    assertTrue(resultat.contains(preparation));
    assertEquals(2,
        service.recupererFiltresTache(null, false, false, false, false).size());
  }

  /** Vérifie le refus de combinaisons contradictoires. */
  @Test
  void testFiltresContradictoires() {
    assertNull(service.recupererFiltresTache(null, true, true, false, false));
    assertNull(service.recupererFiltresTache(null, true, false, true, false));
    assertNull(service.recupererFiltresTache(null, true, false, false, true));
    assertNull(service.recupererFiltresTachePeriode(null, true, true, false,
        false, DEBUT, DEBUT.plusHours(2)));
  }

  /** Vérifie qu'une tâche exécutée conserve sa date et son paiement. */
  @Test
  void testFiltresCumules() {
    Tache executee = ajouterTacheValidee();
    executee.executer();
    Tache payee = planifierTache(DEBUT.plusHours(1), 60);
    payee.valider(8.0);
    planifierTache(DEBUT.plusHours(2), 60);
    assertEquals(3,
        service.recupererFiltresTache(null, false, true, false, false).size());
    assertEquals(2,
        service.recupererFiltresTache(null, false, true, true, false).size());
    Set<Tache> resultat =
        service.recupererFiltresTache(null, false, true, true, true);
    assertEquals(1, resultat.size());
    assertTrue(resultat.contains(executee));
  }

  /** Vérifie que le paiement et la période sont tous deux pris en compte. */
  @Test
  void testRecupererFiltresTachePeriode() {
    final Tache payee = ajouterTacheValidee();
    planifierTache(DEBUT.plusHours(1), 60);
    planifierTache(DEBUT.plusDays(1), 60).valider(8.0);
    Set<Tache> resultat =
        service.recupererFiltresTachePeriode(utilisateur.getEmail(), false,
            true, true, false, DEBUT, DEBUT.plusHours(2));
    assertEquals(1, resultat.size());
    assertTrue(resultat.contains(payee));
  }

  /** Vérifie que les tâches du jour incluent celles qui ne sont pas payées. */
  @Test
  void testRecupererTachesAujourdhui() {
    Tache matin = planifierTache(DEBUT, 60);
    final Tache demain = planifierTache(DEBUT.plusDays(1), 60);
    ajouterTache(utilisateur, equipement);
    assertEquals(1, service.recupererTachesAujourdhui().size());
    assertTrue(service.recupererTachesAujourdhui().contains(matin));
    service.changerDateHeure(DEBUT.plusDays(1));
    assertEquals(1, service.recupererTachesAujourdhui().size());
    assertTrue(service.recupererTachesAujourdhui().contains(demain));
  }

  /** Vérifie que la date simulée reste inchangée si on lui passe null. */
  @Test
  void testChangerDateHeure() {
    LocalDateTime nouvelle = DEBUT.plusHours(3);
    assertTrue(service.changerDateHeure(nouvelle));
    assertEquals(nouvelle, fablab.getDateCourante());
    assertFalse(service.changerDateHeure(null));
    assertEquals(nouvelle, fablab.getDateCourante());
  }

  /**
   * Vérifie le retrait du stock, l'état final et la notification du créateur.
   */
  @Test
  void testExecuterTache() {
    fablab.ajouterExemplaires(consommable, 2);
    Tache tache = planifierTache(DEBUT, 60);
    tache.ajouterConsommableAttendu(consommable, 600);
    tache.ajouterConsommableReserve(consommable, 600);
    tache.valider(22.40);
    assertEquals(0, service.executerTache(tache.getIdentifiant()));
    assertTrue(tache.estExecutee());
    assertEquals(400, fablab.quantiteStock(consommable));
    assertEquals(0, fablab.quantiteReservee(consommable));
    List<Integer> quantites = service.quantitesConsommable(consommable);
    assertEquals(1, quantites.size());
    assertEquals(400, quantites.get(0));
    assertEquals(1, utilisateur.getMessages().size());
    Message avis = utilisateur.getMessages().get(0);
    assertEquals(Gestionnaire.NOM, avis.getExpediteur());
    assertEquals(utilisateur.getEmail(), avis.getDestinataire());
    assertTrue(
        avis.getContenu().contains(String.valueOf(tache.getIdentifiant())));
  }

  /** Vérifie le code -3 pour une tâche inconnue ou déjà exécutée. */
  @Test
  void testExecuterTacheInconnueOuDejaExecutee() {
    assertEquals(-3, service.executerTache(999));
    Tache tache = ajouterTacheValidee();
    assertEquals(0, service.executerTache(tache.getIdentifiant()));
    assertEquals(-3, service.executerTache(tache.getIdentifiant()));
    assertEquals(1, utilisateur.getMessages().size());
  }

  /** Vérifie le code -2 si la tâche est encore en préparation ou impayée. */
  @Test
  void testExecuterTacheNonValidee() {
    Tache tache = ajouterTache(utilisateur, equipement);
    assertEquals(-2, service.executerTache(tache.getIdentifiant()));
    tache.planifier(DEBUT, 60);
    assertEquals(-2, service.executerTache(tache.getIdentifiant()));
    assertFalse(tache.estExecutee());
    assertTrue(utilisateur.getMessages().isEmpty());
  }

  /** Vérifie qu'une validation sans date ne provoque pas d'exception. */
  @Test
  void testExecuterTacheSansDate() {
    Tache tache = ajouterTache(utilisateur, equipement);
    tache.valider(8.0);
    assertEquals(-2, service.executerTache(tache.getIdentifiant()));
    assertFalse(tache.estExecutee());
  }

  /** Vérifie le refus d'une réservation partielle même si le stock suffit. */
  @Test
  void testExecuterTacheReservationIncomplete() {
    fablab.ajouterExemplaires(consommable, 1);
    Tache tache = planifierTache(DEBUT, 60);
    tache.ajouterConsommableAttendu(consommable, 200);
    tache.ajouterConsommableReserve(consommable, 100);
    tache.valider(12.80);
    assertEquals(-2, service.executerTache(tache.getIdentifiant()));
    assertEquals(500, fablab.quantiteStock(consommable));
    assertFalse(tache.estExecutee());
  }

  /** Vérifie qu'aucun retrait partiel n'a lieu si un type manque en stock. */
  @Test
  void testExecuterTacheStockInsuffisant() {
    Consommable autre = new Consommable("ABS", "Fil", 12, 500, "g", true);
    fablab.ajouterConsommable(autre);
    fablab.ajouterExemplaires(consommable, 1);
    Tache tache = planifierTache(DEBUT, 60);
    tache.ajouterConsommableAttendu(consommable, 100);
    tache.ajouterConsommableReserve(consommable, 100);
    tache.ajouterConsommableAttendu(autre, 100);
    tache.ajouterConsommableReserve(autre, 100);
    tache.valider(12.80);
    assertEquals(-2, service.executerTache(tache.getIdentifiant()));
    assertEquals(500, fablab.quantiteStock(consommable));
    assertFalse(tache.estExecutee());
    assertTrue(utilisateur.getMessages().isEmpty());
  }

  /** Vérifie que 9 h 55 est accepté pour une tâche prévue à 10 h. */
  @Test
  void testExecuterTacheCinqMinutesAvant() {
    Tache tache = ajouterTacheValidee();
    fablab.setDateCourante(DEBUT.minusMinutes(5));
    assertEquals(0, service.executerTache(tache.getIdentifiant()));
  }

  /** Vérifie que 10 h 05 est accepté pour une tâche prévue à 10 h. */
  @Test
  void testExecuterTacheCinqMinutesApres() {
    Tache tache = ajouterTacheValidee();
    fablab.setDateCourante(DEBUT.plusMinutes(5));
    assertEquals(0, service.executerTache(tache.getIdentifiant()));
  }

  /** Vérifie le code -1 une seconde avant et après les limites autorisées. */
  @Test
  void testExecuterTacheHorsDelai() {
    Tache tache = ajouterTacheValidee();
    fablab.setDateCourante(DEBUT.minusMinutes(5).minusSeconds(1));
    assertEquals(-1, service.executerTache(tache.getIdentifiant()));
    fablab.setDateCourante(DEBUT.plusMinutes(5).plusSeconds(1));
    assertEquals(-1, service.executerTache(tache.getIdentifiant()));
    assertFalse(tache.estExecutee());
    assertTrue(utilisateur.getMessages().isEmpty());
  }

  /**
   * Une tâche exécutée conserve son historique et ne peut pas être rejouée.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testHistoriqueApresExecution() throws NonConnecteException {
    ServiceUtilisateur client = new ServiceUtilisateur(fablab);
    assertTrue(client.connexion(utilisateur.getEmail(), "1234"));
    Tache tache = ajouterTacheValidee();
    int id = tache.getIdentifiant();
    assertEquals(0, service.executerTache(id));

    assertEquals(-1, client.planifierTache(id, DEBUT.plusDays(1), 120));
    assertEquals(-1, client.validerEtPayerTache(id, 16.0));
    assertEquals(DEBUT, tache.getDebut());
    assertEquals(60, tache.getDuree());
    assertTrue(tache.estExecutee());
    assertEquals(8.0, tache.getPrixPaye());
    assertEquals(1, service.nombreTachesExecutees(equipement, LUNDI, LUNDI));
    assertEquals(-3, service.executerTache(tache.getIdentifiant()));
    assertEquals(1, utilisateur.getMessages().size());
  }

  /**
   * Le refus d'un report avec des secondes préserve le planning partagé.
   *
   * @throws NonConnecteException si la session attendue est absente
   */
  @Test
  void testPlanningSansPerteDeMinutes() throws NonConnecteException {
    ServiceUtilisateur client = new ServiceUtilisateur(fablab);
    assertTrue(client.connexion(utilisateur.getEmail(), "1234"));
    int id = client.creerTache(equipement, "Pièce");
    assertEquals(0, client.planifierTache(id, DEBUT, 60));
    assertEquals(-3, client.planifierTache(id, DEBUT.plusSeconds(30), 60));
    assertEquals(DEBUT, fablab.getTache(id).getDebut());

    Map<LocalDateTime, Integer> libres =
        service.disponibiliteEquipement(equipement, LUNDI, LUNDI);
    Map<LocalDateTime, Integer> occupes =
        service.indisponibiliteEquipement(equipement, LUNDI, LUNDI);
    assertEquals(60, occupes.get(DEBUT));
    assertEquals(1, occupes.size());
    int total = 0;
    for (int duree : libres.values()) {
      total += duree;
    }
    for (int duree : occupes.values()) {
      total += duree;
    }
    assertEquals(540, total);
  }

  /** Vérifie qu'une journée sans réservation offre 540 minutes dès 9 h. */
  @Test
  void testDisponibiliteJourneeVide() {
    Map<LocalDateTime, Integer> libres =
        service.disponibiliteEquipement(equipement, LUNDI, LUNDI);
    assertNotNull(libres);
    assertEquals(1, libres.size());
    assertEquals(540, libres.get(LUNDI.atTime(9, 0)));
    assertTrue(
        service.indisponibiliteEquipement(equipement, LUNDI, LUNDI).isEmpty());
  }

  /** Vérifie les intervalles avant, entre et après deux réservations. */
  @Test
  void testDisponibiliteEquipement() {
    // Réservations créées dans l'ordre inverse pour vérifier le tri.
    planifierTache(LUNDI.atTime(14, 0), 90);
    planifierTache(DEBUT, 60);
    Map<LocalDateTime, Integer> libres =
        service.disponibiliteEquipement(equipement, LUNDI, LUNDI);
    assertEquals(3, libres.size());
    assertEquals(60, libres.get(LUNDI.atTime(9, 0)));
    assertEquals(180, libres.get(LUNDI.atTime(11, 0)));
    assertEquals(150, libres.get(LUNDI.atTime(15, 30)));
  }

  /** Vérifie l'exclusion des autres équipements et des jours hors période. */
  @Test
  void testIndisponibiliteEquipement() {
    Equipement laser = service.creerEquipement("Laser", "Découpe",
        CategorieEquipement.DECOUPEUSE_LASER, 12);
    ajouterTache(utilisateur, laser).planifier(DEBUT.plusHours(2), 60);
    planifierTache(DEBUT.plusDays(1), 60);
    planifierTache(DEBUT, 75);
    Map<LocalDateTime, Integer> occupes =
        service.indisponibiliteEquipement(equipement, LUNDI, LUNDI);
    assertEquals(1, occupes.size());
    assertEquals(75, occupes.get(DEBUT));
  }

  /** Vérifie que le samedi et le dimanche sont exclus d'une période. */
  @Test
  void testPlanningSurPlusieursJours() {
    LocalDate vendredi = LUNDI.minusDays(3);
    Map<LocalDateTime, Integer> libres =
        service.disponibiliteEquipement(equipement, vendredi, LUNDI);
    assertEquals(2, libres.size());
    assertEquals(540, libres.get(vendredi.atTime(9, 0)));
    assertEquals(540, libres.get(LUNDI.atTime(9, 0)));
    assertTrue(service.disponibiliteEquipement(equipement, vendredi.plusDays(1),
        vendredi.plusDays(2)).isEmpty());
  }

  /** Vérifie qu'il n'y a pas de trou entre deux réservations consécutives. */
  @Test
  void testJourneeEntierementReservee() {
    planifierTache(LUNDI.atTime(9, 0), 180);
    planifierTache(LUNDI.atTime(12, 0), 360);
    assertTrue(
        service.disponibiliteEquipement(equipement, LUNDI, LUNDI).isEmpty());
    assertEquals(100, service.tauxOccupationMoyen(equipement, LUNDI, LUNDI));
  }

  /**
   * Vérifie que deux réservations qui se chevauchent ne comptent qu'une fois.
   */
  @Test
  void testCreneauxQuiSeChevauchent() {
    planifierTache(DEBUT, 120);
    planifierTache(DEBUT.plusHours(1), 120);
    Map<LocalDateTime, Integer> occupes =
        service.indisponibiliteEquipement(equipement, LUNDI, LUNDI);
    assertEquals(1, occupes.size());
    assertEquals(180, occupes.get(DEBUT));
    assertEquals(33, service.tauxOccupationMoyen(equipement, LUNDI, LUNDI));
  }

  /** Vérifie que seules les minutes entre 9 h et 18 h sont comptées. */
  @Test
  void testLimitesHoraires() {
    planifierTache(LUNDI.atTime(8, 30), 60);
    planifierTache(LUNDI.atTime(17, 0), 120);
    Map<LocalDateTime, Integer> occupes =
        service.indisponibiliteEquipement(equipement, LUNDI, LUNDI);
    assertEquals(2, occupes.size());
    assertEquals(30, occupes.get(LUNDI.atTime(9, 0)));
    assertEquals(60, occupes.get(LUNDI.atTime(17, 0)));
    Map<LocalDateTime, Integer> libres =
        service.disponibiliteEquipement(equipement, LUNDI, LUNDI);
    assertEquals(1, libres.size());
    assertEquals(450, libres.get(LUNDI.atTime(9, 30)));
  }

  /** Vérifie les valeurs d'erreur du planning et des statistiques. */
  @Test
  void testPlanningInvalide() {
    Equipement inconnu = new Equipement("Autre", "Laser",
        CategorieEquipement.DECOUPEUSE_LASER, 6);
    assertNull(service.disponibiliteEquipement(inconnu, LUNDI, LUNDI));
    assertNull(service.indisponibiliteEquipement(null, LUNDI, LUNDI));
    assertNull(service.disponibiliteEquipement(equipement, null, LUNDI));
    assertNull(service.indisponibiliteEquipement(equipement, LUNDI,
        LUNDI.minusDays(1)));
    assertEquals(-1, service.tauxOccupationMoyen(inconnu, LUNDI, LUNDI));
    assertEquals(-1, service.tauxOccupationMoyen(equipement, LUNDI, null));
    assertEquals(-1, service.nombreTachesExecutees(inconnu, LUNDI, LUNDI));
    assertEquals(-1,
        service.nombreTachesExecutees(equipement, LUNDI, LUNDI.minusDays(1)));
  }

  /** Vérifie l'arrondi de 135 minutes sur deux jours ouvrés, soit 12,5 %. */
  @Test
  void testTauxOccupationMoyen() {
    planifierTache(DEBUT, 135);
    assertEquals(25, service.tauxOccupationMoyen(equipement, LUNDI, LUNDI));
    assertEquals(13,
        service.tauxOccupationMoyen(equipement, LUNDI, LUNDI.plusDays(1)));
    assertEquals(0, service.tauxOccupationMoyen(equipement, LUNDI.plusDays(5),
        LUNDI.plusDays(6)));
  }

  /** Vérifie le comptage selon l'équipement, la période et l'état. */
  @Test
  void testNombreTachesExecutees() {
    ajouterTacheValidee().executer();
    planifierTache(DEBUT.plusHours(2), 60);
    Tache demain = planifierTache(DEBUT.plusDays(1), 60);
    demain.valider(8.0);
    demain.executer();
    Equipement laser = service.creerEquipement("Laser", "Découpe",
        CategorieEquipement.DECOUPEUSE_LASER, 12);
    Tache autre = ajouterTache(utilisateur, laser);
    autre.planifier(DEBUT, 60);
    autre.valider(12);
    autre.executer();
    assertEquals(1, service.nombreTachesExecutees(equipement, LUNDI, LUNDI));
    assertEquals(2,
        service.nombreTachesExecutees(equipement, LUNDI, LUNDI.plusDays(1)));
  }

  /** Vérifie qu'un message privé n'est reçu que par son destinataire. */
  @Test
  void testEnvoyerMessage() {
    final Utilisateur autre = ajouterUtilisateur();
    assertTrue(service.envoyerMessage("Bonjour", utilisateur.getEmail()));
    assertEquals(1, utilisateur.getMessages().size());
    Message message = utilisateur.getMessages().get(0);
    assertEquals("Bonjour", message.getContenu());
    assertEquals(Gestionnaire.NOM, message.getExpediteur());
    assertEquals(utilisateur.getEmail(), message.getDestinataire());
    assertFalse(message.isLu());
    assertTrue(autre.getMessages().isEmpty());
  }

  /** Vérifie le refus d'un message vide ou d'un destinataire inconnu. */
  @Test
  void testMessageInvalide() {
    assertFalse(service.envoyerMessage(null, utilisateur.getEmail()));
    assertFalse(service.envoyerMessage("   ", utilisateur.getEmail()));
    assertFalse(service.envoyerMessage("Bonjour", "inconnu@mail.fr"));
    assertFalse(service.diffuserMessage(""));
    assertFalse(service.diffuserMessage(null));
    assertTrue(utilisateur.getMessages().isEmpty());
  }

  /** Vérifie qu'une diffusion crée un message indépendant par utilisateur. */
  @Test
  void testDiffuserMessage() {
    Utilisateur autre = ajouterUtilisateur();
    assertTrue(service.diffuserMessage("Fermeture à 18 h"));
    assertEquals(1, utilisateur.getMessages().size());
    assertEquals(1, autre.getMessages().size());
    Message premier = utilisateur.getMessages().get(0);
    Message second = autre.getMessages().get(0);
    assertEquals("Fermeture à 18 h", premier.getContenu());
    assertEquals(premier.getContenu(), second.getContenu());
    assertEquals(autre.getEmail(), second.getDestinataire());
    premier.marquerCommeLu();
    assertFalse(second.isLu());
  }

  /**
   * Vérifie le passage des messages non lus dans l'historique du gestionnaire.
   */
  @Test
  void testRecupererMessagesNonLus() {
    Message message = new Message(utilisateur.getEmail(), Gestionnaire.NOM,
        "Ma pièce est-elle prête ?");
    fablab.getGestionnaire().ajouterMessage(message);
    assertTrue(service.recupererMessagesLus().isEmpty());
    List<Message> recus = service.recupererMessagesNonLus();
    assertEquals(1, recus.size());
    assertSame(message, recus.get(0));
    assertTrue(message.isLu());
    assertTrue(service.recupererMessagesNonLus().isEmpty());
    assertEquals(recus, service.recupererMessagesLus());
  }

  /** Vérifie que consulter les messages lus ne marque pas les nouveaux. */
  @Test
  void testRecupererMessagesLus() {
    Message ancien =
        new Message(utilisateur.getEmail(), Gestionnaire.NOM, "Un");
    Message nouveau =
        new Message(utilisateur.getEmail(), Gestionnaire.NOM, "Deux");
    ancien.marquerCommeLu();
    fablab.getGestionnaire().ajouterMessage(ancien);
    fablab.getGestionnaire().ajouterMessage(nouveau);

    List<Message> lus = service.recupererMessagesLus();
    assertEquals(1, lus.size());
    assertEquals(ancien, lus.get(0));
    assertFalse(nouveau.isLu());

    // Cet appel marque le nouveau message comme lu.
    List<Message> nonLus = service.recupererMessagesNonLus();
    assertEquals(1, nonLus.size());
    assertEquals(nouveau, nonLus.get(0));

    lus = service.recupererMessagesLus();
    assertEquals(2, lus.size());
    assertEquals(ancien, lus.get(0));
    assertEquals(nouveau, lus.get(1));
  }
}
