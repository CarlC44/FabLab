package fablab;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;

/**
 * Services de l'utilisateur. La session, les tâches et le stock appartiennent
 * au même fablab que celui du gestionnaire.
 *
 * @author Carl Chrys
 * @see InterUtilisateur
 */
public class ServiceUtilisateur implements InterUtilisateur {

  /** Les 15 minutes de préparation et les 15 de nettoyage sont incluses. */
  private static final int DUREE_MINIMALE_EXCLUE = 30;

  /** Écart toléré en centimes pour les calculs en double. */
  private static final double TOLERANCE_CENTIMES = 0.000000001;

  /** Écart maximal en euros pour comparer le paiement au devis. */
  private static final double TOLERANCE_PAIEMENT = 0.000000001;

  /** Données et session partagées entre les deux services. */
  private final Fablab fablab;

  /** Service utilisé pour les recherches et les consultations du planning. */
  private final ServiceGestionnaire gestionnaire;

  /**
   * Construit la façade utilisateur sur le fablab partagé.
   *
   * @param fablab le fablab utilisé par les deux services
   */
  public ServiceUtilisateur(Fablab fablab) {
    this.fablab = fablab;
    this.gestionnaire = new ServiceGestionnaire(fablab);
  }

  /**
   * Vérifie si un champ obligatoire a été laissé vide.
   *
   * @param texte le texte à vérifier
   * @return true si le texte est nul ou vide après suppression des espaces aux
   *         extrémités
   */
  private static boolean estVide(String texte) {
    return texte == null || texte.trim().isEmpty();
  }

  /**
   * Vérifie la session avant d'accéder aux données personnelles.
   *
   * @return l'utilisateur connecté au fablab
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  private Utilisateur utilisateurConnecte() throws NonConnecteException {
    Utilisateur utilisateur = fablab.getUtilisateurConnecte();
    if (utilisateur == null) {
      throw new NonConnecteException("Aucun utilisateur connecté.");
    }
    return utilisateur;
  }

  /**
   * Vérifie le domaine situé après l'arobase. Un tiret doit rester à
   * l'intérieur d'un nom, par exemple dans « mon-mail.fr ».
   *
   * @param domaine la partie de l'adresse qui suit l'arobase
   * @return true si le domaine et son extension sont valides
   */
  private static boolean domaineValide(String domaine) {
    int point = domaine.lastIndexOf('.');
    if (point <= 0 || domaine.length() - point - 1 < 2) {
      return false;
    }
    if (domaine.startsWith(".") || domaine.startsWith("-")
        || domaine.contains("..") || domaine.contains(".-")
        || domaine.contains("-.")) {
      return false;
    }

    // Avant l'extension, on accepte les lettres, chiffres, points et tirets.
    for (int i = 0; i < point; i++) {
      char c = domaine.charAt(i);
      if (!Character.isLetterOrDigit(c) && c != '.' && c != '-') {
        return false;
      }
    }
    // L'extension du domaine contient au moins deux lettres.
    for (int i = point + 1; i < domaine.length(); i++) {
      if (!Character.isLetter(domaine.charAt(i))) {
        return false;
      }
    }
    return true;
  }

  /**
   * Vérifie les adresses usuelles du fablab, par exemple lea.m+tp@etu.mail.fr.
   *
   * @param email l'adresse à vérifier
   * @return true si les deux parties de l'adresse sont valides
   */
  private static boolean emailValide(String email) {
    if (estVide(email)) {
      return false;
    }
    int arobase = email.indexOf('@');
    if (arobase <= 0 || arobase != email.lastIndexOf('@')) {
      return false;
    }

    String nom = email.substring(0, arobase);
    if (nom.startsWith(".") || nom.endsWith(".") || nom.contains("..")) {
      return false;
    }
    String signesAutorises = ".!#$%&'*+-/=?^_`{|}~";
    for (int i = 0; i < nom.length(); i++) {
      char c = nom.charAt(i);
      if (!Character.isLetterOrDigit(c) && signesAutorises.indexOf(c) < 0) {
        return false;
      }
    }
    return domaineValide(email.substring(arobase + 1));
  }

  /**
   * Crée un compte sans ouvrir de session.
   *
   * @param email l'adresse électronique du nouvel utilisateur
   * @param mdp le mot de passe choisi
   * @param info les informations personnelles du nouvel utilisateur
   * @return 0 en cas de succès, -1 si l'adresse est déjà utilisée, -2 si
   *         l'adresse ou le mot de passe est vide, -3 si le nom ou le prénom
   *         manque et -4 si le format de l'adresse est incorrect
   */
  @Override
  public int inscription(String email, String mdp,
      InformationPersonnelle info) {
    if (estVide(email) || estVide(mdp)) {
      return -2;
    }
    if (fablab.getUtilisateur(email) != null) {
      return -1;
    }
    if (info == null || estVide(info.getNom()) || estVide(info.getPrenom())) {
      return -3;
    }
    if (!emailValide(email)) {
      return -4;
    }
    Utilisateur utilisateur = new Utilisateur(email, mdp, info);
    if (fablab.ajouterUtilisateur(utilisateur)) {
      return 0;
    }
    return -1;
  }

  /**
   * Ouvre une session si les identifiants sont corrects. Un échec laisse la
   * session en cours inchangée.
   *
   * @param email l'adresse utilisée lors de l'inscription
   * @param mdp le mot de passe à vérifier
   * @return true si la connexion a réussi
   */
  @Override
  public boolean connexion(String email, String mdp) {
    Utilisateur utilisateur = fablab.getUtilisateur(email);
    if (utilisateur == null || estVide(mdp)
        || !utilisateur.verifierMotDePasse(mdp)) {
      return false;
    }
    fablab.setUtilisateurConnecte(utilisateur);
    return true;
  }

  /**
   * Ferme la session en cours sans supprimer le compte.
   *
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public void deconnexion() throws NonConnecteException {
    utilisateurConnecte();
    fablab.setUtilisateurConnecte(null);
  }

  /**
   * Consulte le catalogue des équipements.
   *
   * @return les équipements dans leur ordre de création
   */
  @Override
  public Set<Equipement> tousLesEquipements() {
    return fablab.getEquipements();
  }

  /**
   * Filtre les équipements par catégorie.
   *
   * @param categorie la catégorie recherchée
   * @return les équipements de cette catégorie, ou un ensemble vide si aucun ne
   *         correspond
   */
  @Override
  public Set<Equipement> equipementsCategorie(CategorieEquipement categorie) {
    return gestionnaire.equipementsCategorie(categorie);
  }

  /**
   * Recherche un équipement à partir de son nom.
   *
   * @param nom le nom recherché
   * @return l'équipement enregistré ou null si le nom est inconnu
   */
  @Override
  public Equipement equipementNom(String nom) {
    return fablab.getEquipement(nom);
  }

  /**
   * Consulte le catalogue des consommables.
   *
   * @return les types de consommables enregistrés dans le fablab
   */
  @Override
  public Set<Consommable> tousLesConsommables() {
    return fablab.getConsommables();
  }

  /**
   * Recherche les consommables acceptés par un équipement.
   *
   * @param equipement l'équipement concerné
   * @return les types autorisés ou null si l'équipement est inconnu
   */
  @Override
  public Set<Consommable> consommablesEquipement(Equipement equipement) {
    return gestionnaire.recupererConsommablesEquipement(equipement);
  }

  /**
   * Consulte les créneaux libres des jours ouvrés de la période.
   *
   * @param equipement l'équipement concerné
   * @param debut le premier jour inclus
   * @param fin le dernier jour inclus
   * @return le début de chaque créneau associé à sa durée en minutes, ou null
   *         si l'équipement ou la période est invalide
   */
  @Override
  public Map<LocalDateTime, Integer> disponibiliteEquipement(
      Equipement equipement, LocalDate debut, LocalDate fin) {
    return gestionnaire.disponibiliteEquipement(equipement, debut, fin);
  }

  /**
   * Consulte les créneaux réservés des jours ouvrés de la période.
   *
   * @param equipement l'équipement concerné
   * @param debut le premier jour inclus
   * @param fin le dernier jour inclus
   * @return le début de chaque créneau associé à sa durée en minutes, ou null
   *         si l'équipement ou la période est invalide
   */
  @Override
  public Map<LocalDateTime, Integer> indisponibiliteEquipement(
      Equipement equipement, LocalDate debut, LocalDate fin) {
    return gestionnaire.indisponibiliteEquipement(equipement, debut, fin);
  }

  /**
   * Crée une tâche au nom de l'utilisateur connecté. La planification et les
   * réservations se font ensuite.
   *
   * @param equipement l'équipement à utiliser
   * @param description la description facultative du travail
   * @return le numéro de la nouvelle tâche ou -1 si la création échoue
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public int creerTache(Equipement equipement, String description)
      throws NonConnecteException {
    final Utilisateur auteur = utilisateurConnecte();
    if (equipement == null) {
      return -1;
    }
    // Le prix et les consommables doivent provenir de la machine enregistrée.
    Equipement connu = fablab.getEquipement(equipement.getNom());
    if (connu == null) {
      return -1;
    }
    // Une tâche ajoutée directement au fablab peut déjà porter ce numéro.
    int id = fablab.creerIdentifiantTache();
    while (fablab.getTache(id) != null) {
      id = fablab.creerIdentifiantTache();
    }
    Tache nouvelle = new Tache(id, auteur.getEmail(), connu, description);
    if (fablab.ajouterTache(nouvelle)) {
      return id;
    }
    return -1;
  }

  /**
   * Cherche la tâche enregistrée pour les opérations internes du service.
   *
   * @param id l'identifiant de la tâche
   * @return la tâche du créateur connecté ou null si elle est inaccessible
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  private Tache tacheUtilisateur(int id) throws NonConnecteException {
    Utilisateur auteur = utilisateurConnecte();
    Tache cible = fablab.getTache(id);
    if (cible == null || !auteur.getEmail().equals(cible.getEmailCreateur())) {
      return null;
    }
    return cible;
  }

  /**
   * Vérifie que le créateur peut encore préparer ou annuler la tâche.
   *
   * @param id l'identifiant de la tâche
   * @return la tâche si elle est modifiable, sinon null
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  private Tache tacheModifiable(int id) throws NonConnecteException {
    Tache cible = tacheUtilisateur(id);
    if (cible == null || cible.isPayee()) {
      return null;
    }
    if (cible.estEnPreparation() || cible.estPlanifiee()) {
      return cible;
    }
    return null;
  }

  /**
   * Copie les données d'une tâche pour la consultation. La copie conserve le
   * même équipement, mais possède ses propres quantités et son propre état.
   *
   * @param source la tâche enregistrée dans le fablab
   * @return une copie qui ne sera pas ajoutée au fablab
   */
  private Tache copierTache(Tache source) {
    Tache copie = new Tache(source.getIdentifiant(), source.getEmailCreateur(),
        source.getEquipement(), source.getDescription());
    copie.setImage(source.getImage());

    Map<Consommable, Integer> besoins = source.getConsommablesAttendus();
    for (Consommable type : besoins.keySet()) {
      copie.ajouterConsommableAttendu(type, besoins.get(type));
    }
    Map<Consommable, Integer> reserves = source.getConsommablesReserves();
    for (Consommable type : reserves.keySet()) {
      copie.ajouterConsommableReserve(type, reserves.get(type));
    }

    // Reproduire les étapes dans l'ordre pour conserver l'état final.
    if (source.getDebut() != null) {
      copie.planifier(source.getDebut(), source.getDuree());
    }
    if (source.isPayee()) {
      copie.valider(source.getPrixPaye());
    }
    if (source.estExecutee()) {
      copie.executer();
    }
    return copie;
  }

  /**
   * Consulte une tâche à la date de l'appel. Pour voir les changements
   * ultérieurs, il faut la demander de nouveau au service.
   *
   * @param tache l'identifiant de la tâche
   * @return une copie de la tâche ou null si elle est inaccessible
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public Tache recupererTache(int tache) throws NonConnecteException {
    Tache cible = tacheUtilisateur(tache);
    if (cible == null) {
      return null;
    }
    return copierTache(cible);
  }

  /**
   * Recherche le consommable enregistré et vérifie sa compatibilité avec la
   * machine.
   *
   * @param tache la tâche en préparation
   * @param cons le type de consommable demandé
   * @return le type enregistré ou null si le consommable est inconnu ou
   *         incompatible
   */
  private Consommable typeAutorise(Tache tache, Consommable cons) {
    if (cons == null) {
      return null;
    }
    Consommable type = fablab.getConsommable(cons.getNom());
    if (type == null
        || !tache.getEquipement().getConsommablesAutorises().contains(type)) {
      return null;
    }
    return type;
  }

  /**
   * Vérifie qu'un consommable non sécable est demandé par exemplaires entiers.
   *
   * @param type le type de consommable demandé
   * @param quantite la quantité demandée dans l'unité du consommable
   * @return true si la quantité est positive et respecte le conditionnement
   */
  private static boolean quantiteValide(Consommable type, int quantite) {
    int taille = type.getQuantiteInitiale();
    if (quantite <= 0 || taille <= 0) {
      return false;
    }
    if (type.isSecable()) {
      return true;
    }
    // Par exemple, pour des lots indivisibles de 10, 20 convient mais 15 non.
    return quantite % taille == 0;
  }

  /**
   * Cherche une quantité dans les besoins ou les réservations d'une tâche.
   *
   * @param quantites les quantités par type de consommable
   * @param type le consommable recherché
   * @return la quantité enregistrée ou 0 si le type est absent
   */
  private static int quantitePour(Map<Consommable, Integer> quantites,
      Consommable type) {
    if (quantites.containsKey(type)) {
      return quantites.get(type);
    }
    return 0;
  }

  /**
   * Ajoute une quantité aux besoins de la tâche. Les demandes successives pour
   * le même type se cumulent sans réserver de stock.
   *
   * @param tache l'identifiant de la tâche
   * @param cons le type de consommable demandé
   * @param quantite la quantité à ajouter aux besoins
   * @return 0 en cas de succès, -1 si la tâche ne peut plus être préparée ou
   *         est inaccessible, -2 si le type est incompatible et -3 si la
   *         quantité est invalide ou trop grande
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public int ajouterConsommableAttenduTache(int tache, Consommable cons,
      int quantite) throws NonConnecteException {
    Tache cible = tacheModifiable(tache);
    if (cible == null) {
      return -1;
    }
    Consommable type = typeAutorise(cible, cons);
    if (type == null) {
      return -2;
    }
    int attendu = quantitePour(cible.getConsommablesAttendus(), type);
    // Vérifier avant l'addition évite de dépasser la capacité d'un int.
    if (!quantiteValide(type, quantite)
        || quantite > Integer.MAX_VALUE - attendu) {
      return -3;
    }
    cible.ajouterConsommableAttendu(type, quantite);
    return 0;
  }

  /**
   * Réserve tout ou partie de la quantité restant à fournir pour la tâche.
   *
   * @param tache l'identifiant de la tâche
   * @param cons le type de consommable demandé
   * @param quantite la quantité supplémentaire à réserver
   * @return 0 en cas de succès, -1 si la tâche est inaccessible ou non
   *         modifiable, -2 si le type est incompatible, -3 si la quantité est
   *         invalide ou le stock insuffisant et -4 si la demande dépasse le
   *         besoin restant
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public int ajouterConsommableDuStockTache(int tache, Consommable cons,
      int quantite) throws NonConnecteException {
    Tache cible = tacheModifiable(tache);
    if (cible == null) {
      return -1;
    }
    Consommable type = typeAutorise(cible, cons);
    if (type == null) {
      return -2;
    }
    if (!quantiteValide(type, quantite)) {
      return -3;
    }
    int attendu = quantitePour(cible.getConsommablesAttendus(), type);
    int reserve = quantitePour(cible.getConsommablesReserves(), type);
    int resteAreserver = attendu - reserve;
    if (quantite > resteAreserver) {
      return -4;
    }
    if (quantite > fablab.quantiteDisponible(type)) {
      return -3;
    }
    // Le fablab tient compte de cette réservation dans le stock disponible.
    // Le stock physique ne diminue qu'à l'exécution de la tâche.
    cible.ajouterConsommableReserve(type, quantite);
    return 0;
  }

  /**
   * Vérifie que les réservations couvrent tous les besoins de la tâche.
   *
   * @param tache l'identifiant de la tâche
   * @return true si la tâche est encore modifiable et si tous les besoins sont
   *         couverts
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public boolean verifierTousConsommablesReserves(int tache)
      throws NonConnecteException {
    Tache cible = tacheModifiable(tache);
    if (cible == null) {
      return false;
    }
    return cible.tousConsommablesReserves();
  }

  /**
   * Consulte les besoins déclarés pour la tâche.
   *
   * @param tache l'identifiant de la tâche
   * @return une copie des quantités attendues par type ou null si la tâche est
   *         inaccessible
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public Map<Consommable, Integer> listeConsommablesAttendusTache(int tache)
      throws NonConnecteException {
    Tache cible = tacheUtilisateur(tache);
    if (cible == null) {
      return null;
    }
    return cible.getConsommablesAttendus();
  }

  /**
   * Consulte les réservations déjà faites pour la tâche.
   *
   * @param tache l'identifiant de la tâche
   * @return une copie des quantités réservées par type ou null si la tâche est
   *         inaccessible
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public Map<Consommable, Integer> listeConsommableReservesTache(int tache)
      throws NonConnecteException {
    Tache cible = tacheUtilisateur(tache);
    if (cible == null) {
      return null;
    }
    return cible.getConsommablesReserves();
  }

  /**
   * Soustrait les quantités réservées des quantités attendues. Un résultat vide
   * indique que tous les besoins sont couverts.
   *
   * @param tache l'identifiant de la tâche
   * @return les quantités encore manquantes par type ou null si la tâche est
   *         inaccessible
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public Map<Consommable, Integer> consommablesNonReservesTache(int tache)
      throws NonConnecteException {
    Tache cible = tacheUtilisateur(tache);
    if (cible == null) {
      return null;
    }
    Map<Consommable, Integer> besoins = cible.getConsommablesAttendus();
    Map<Consommable, Integer> reserves = cible.getConsommablesReserves();
    Map<Consommable, Integer> manquants = new LinkedHashMap<>();

    for (Consommable type : besoins.keySet()) {
      int attendu = besoins.get(type);
      int reserve = quantitePour(reserves, type);
      int reste = attendu - reserve;
      if (reste > 0) {
        manquants.put(type, reste);
      }
    }
    return manquants;
  }

  /**
   * Vérifie le créneau sans déplacer la tâche. Cette vérification sert à la
   * planification et au paiement.
   *
   * @param cible la tâche à placer dans le planning
   * @param debut la date et l'heure de début
   * @param duree la durée totale en minutes, préparation et nettoyage compris
   * @return 0 si le créneau convient, -2 en cas de conflit, -3 si le début est
   *         absent, passé, hors jour ouvré ou contient des secondes, -4 hors
   *         des horaires et -5 pour une durée de 30 minutes ou moins
   */
  private int verifierCreneau(Tache cible, LocalDateTime debut, int duree) {
    // Les durées libres et occupées sont exprimées en minutes entières.
    if (debut == null || debut.getSecond() != 0 || debut.getNano() != 0
        || debut.isBefore(fablab.getDateCourante())
        || !OutilsPlanning.estJourOuvre(debut.toLocalDate())) {
      return -3;
    }
    if (duree <= DUREE_MINIMALE_EXCLUE) {
      return -5;
    }
    if (duree > OutilsPlanning.MINUTES_JOURNEE
        || !OutilsPlanning.creneauDansHoraires(debut, duree)) {
      return -4;
    }
    for (Tache autre : OutilsPlanning.tachesPlanifiees(fablab,
        cible.getEquipement())) {
      // Lors d'un report, la tâche peut réutiliser son ancien créneau.
      if (autre.equals(cible) || autre.getEtat() == EtatTache.ABANDONNE) {
        continue;
      }
      if (OutilsPlanning.chevauche(debut, duree, autre.getDebut(),
          autre.getDuree())) {
        return -2;
      }
    }
    return 0;
  }

  /**
   * Réserve un créneau ou déplace une tâche déjà planifiée. Si la demande
   * échoue, l'ancien créneau reste réservé. Un début avec des secondes ou des
   * fractions de seconde renvoie -3.
   *
   * @param tache l'identifiant de la tâche
   * @param debut la date et l'heure de début
   * @param duree la durée totale en minutes, préparation et nettoyage compris
   * @return 0 en cas de succès, -1 si la tâche est inaccessible ou non
   *         modifiable, -2 si la machine est occupée, -3 si la date est
   *         invalide, -4 hors de la plage de 9 h à 18 h et -5 si la durée ne
   *         dépasse pas 30 minutes
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public int planifierTache(int tache, LocalDateTime debut, int duree)
      throws NonConnecteException {
    Tache cible = tacheModifiable(tache);
    if (cible == null) {
      return -1;
    }
    int erreur = verifierCreneau(cible, debut, duree);
    if (erreur != 0) {
      return erreur;
    }
    cible.planifier(debut, duree);
    return 0;
  }

  /**
   * Calcule le prix de la réservation et des consommables au prorata des
   * quantités attendues.
   *
   * @param cible la tâche planifiée
   * @return le montant total en euros, arrondi au centime supérieur
   */
  private double cout(Tache cible) {
    // Le tarif est horaire et la durée est donnée en minutes.
    double prixHoraire = cible.getEquipement().getPrixHoraire();
    double total = prixHoraire * (cible.getDuree() - 30) / 60.0;

    // Le devis inclut tous les besoins, même avant la fin des réservations.
    // Par exemple, 250 g sur une bobine de 500 g coûtent la moitié du prix.
    Map<Consommable, Integer> besoins = cible.getConsommablesAttendus();
    for (Consommable type : besoins.keySet()) {
      int quantite = besoins.get(type);
      double prixExemplaire = type.getPrixExemplaire();
      total += prixExemplaire * quantite / type.getQuantiteInitiale();
    }

    // En double, 0,10 + 0,20 peut donner un peu plus de 0,30.
    // Sans cette correction, Math.ceil pourrait donc facturer 0,31 €.
    double centimes = total * 100;
    long entierProche = Math.round(centimes);
    double ecart = Math.abs(centimes - entierProche);
    if (entierProche > 0 && ecart < TOLERANCE_CENTIMES) {
      centimes = entierProche;
    }

    // Arrondir une seule fois, après avoir additionné tous les coûts.
    return Math.ceil(centimes) / 100.0;
  }

  /**
   * Calcule le devis une fois que la planification a fixé la durée.
   *
   * @param tache l'identifiant de la tâche
   * @return le coût en euros ou -1.0 si la tâche est inaccessible ou sans date
   *         de début
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public double calculerCoutTache(int tache) throws NonConnecteException {
    Tache cible = tacheUtilisateur(tache);
    if (cible == null || cible.getDebut() == null) {
      return -1.0;
    }
    return cout(cible);
  }

  /**
   * Vérifie le créneau, les réservations et le montant avant de valider la
   * tâche. Après paiement, seule l'image reste modifiable.
   *
   * @param tache l'identifiant de la tâche
   * @param prix le montant proposé en euros
   * @return 0 en cas de succès, -1 si la tâche ne peut pas être validée et -2
   *         si le montant est incorrect
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public int validerEtPayerTache(int tache, double prix)
      throws NonConnecteException {
    Tache cible = tacheModifiable(tache);
    if (cible == null || !cible.estPlanifiee()
        || !cible.tousConsommablesReserves()) {
      return -1;
    }
    // Le début de la tâche peut être passé depuis sa planification.
    if (verifierCreneau(cible, cible.getDebut(), cible.getDuree()) != 0) {
      return -1;
    }
    // En double, 0,10 + 0,20 peut dépasser très légèrement 0,30.
    double montant = cout(cible);
    if (!Double.isFinite(prix) || !Double.isFinite(montant) || prix < 0
        || Math.abs(prix - montant) > TOLERANCE_PAIEMENT) {
      return -2;
    }
    // Conserver exactement le montant du devis.
    cible.valider(montant);
    return 0;
  }

  /**
   * Supprime définitivement une tâche encore modifiable.
   *
   * @param tache l'identifiant de la tâche
   * @return true si la tâche a été supprimée
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public boolean annulerTache(int tache) throws NonConnecteException {
    if (tacheModifiable(tache) == null) {
      return false;
    }
    // La suppression libère à la fois le créneau et les réservations de stock.
    return fablab.supprimerTache(tache);
  }

  /**
   * Ajoute ou remplace l'image d'une tâche du créateur connecté, même après
   * paiement ou exécution. En cas d'échec, l'image précédente est conservée.
   *
   * @param tache l'identifiant de la tâche
   * @param fichier le chemin du fichier image
   * @return 0 en cas de succès, -1 si la tâche est inaccessible, -2 si le
   *         fichier est illisible ou absent et -3 si son contenu ne correspond
   *         pas à une image reconnue
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public int ajouterImageTache(int tache, String fichier)
      throws NonConnecteException {
    Tache cible = tacheUtilisateur(tache);
    if (cible == null) {
      return -1;
    }
    if (estVide(fichier)) {
      return -2;
    }
    File image = new File(fichier);
    try {
      if (!image.isFile() || !image.canRead()) {
        return -2;
      }
      // L'extension du fichier ne garantit pas que son contenu est une image.
      if (ImageIO.read(image) == null) {
        return -3;
      }
    } catch (javax.imageio.IIOException erreur) {
      return -3;
    } catch (IOException | SecurityException erreur) {
      return -2;
    }
    cible.setImage(fichier);
    return 0;
  }

  /**
   * Sélectionne les tâches de l'utilisateur connecté selon leur état
   * d'exécution.
   *
   * @param realisees true pour les tâches exécutées, false pour les autres
   * @return des copies des tâches correspondant au choix de l'utilisateur
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public Set<Tache> recupererTachesUtilisateur(boolean realisees)
      throws NonConnecteException {
    String email = utilisateurConnecte().getEmail();
    Set<Tache> resultat = new LinkedHashSet<>();
    for (Tache tache : fablab.getTaches()) {
      if (email.equals(tache.getEmailCreateur())
          && tache.estExecutee() == realisees) {
        resultat.add(copierTache(tache));
      }
    }
    return resultat;
  }

  /**
   * Envoie un message au gestionnaire au nom de l'utilisateur connecté.
   *
   * @param message le texte à envoyer, ignoré si sa valeur est null
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public void envoyerMessageGestionnaire(String message)
      throws NonConnecteException {
    Utilisateur auteur = utilisateurConnecte();
    if (message != null) {
      Message envoi = new Message(auteur.getEmail(), Gestionnaire.NOM, message);
      fablab.getGestionnaire().ajouterMessage(envoi);
    }
  }

  /**
   * Récupère les messages non lus et les marque comme lus. Une seconde
   * consultation ne renvoie que les nouveaux messages.
   *
   * @return les messages qui étaient non lus, du plus ancien au plus récent
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public List<Message> recupererMessagesNonLus() throws NonConnecteException {
    return OutilsMessages.recupererNonLus(utilisateurConnecte().getMessages());
  }

  /**
   * Consulte les messages déjà lus par l'utilisateur connecté.
   *
   * @return les messages lus, du plus ancien au plus récent
   * @throws NonConnecteException si aucun utilisateur n'est connecté
   */
  @Override
  public List<Message> recupererMessagesLus() throws NonConnecteException {
    return OutilsMessages.recupererLus(utilisateurConnecte().getMessages());
  }
}
