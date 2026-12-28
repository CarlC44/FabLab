package fablab;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;

/**
 * Classe des services offerts au gestionnaire.
 *
 * @author Carl Chrys
 */
public class ServiceGestionnaire implements InterGestionnaire {

  /**
   * État partagé du fablab, commun aux deux façades.
   */

  private final Fablab fablab;

  /**
   * Écart autorisé autour de l'heure de début pour exécuter une tâche.
   */
  private static final int TOLERANCE_MINUTES = 5;

  /**
   * Crée la façade du gestionnaire.
   *
   * @param fablab à utiliser
   */
  public ServiceGestionnaire(Fablab fablab) {
    this.fablab = fablab;
  }

  /**
   * Crée un équipement et l'ajoute au fablab.
   *
   * @param nom le nom unique de l'équipement
   * @param description la description de l'équipement
   * @param categorie la catégorie de l'équipement
   * @param prixHoraire le coût horaire d'utilisation
   * @return l'équipement créé ou null si un paramètre est invalide ou le nom
   *         déjà utilisé
   */
  @Override
  public Equipement creerEquipement(String nom, String description,
      CategorieEquipement categorie, double prixHoraire) {
    if (estVide(nom) || description == null || categorie == null
        || !prixValide(prixHoraire)) {
      return null;
    }
    Equipement equipement =
        new Equipement(nom, description, categorie, prixHoraire);
    if (fablab.ajouterEquipement(equipement)) {
      return equipement;
    }
    return null;
  }

  /**
   * Associe une photo à un équipement du fablab.
   *
   * @param equipement l'équipement concerné
   * @param fichier le chemin du fichier image
   * @return true si la photo a été ajoutée, false si l'équipement ou le fichier
   *         est invalide
   */
  @Override
  public boolean ajouterPhotoEquipement(Equipement equipement, String fichier) {
    Equipement connu = equipementConnu(equipement);
    if (connu == null || estVide(fichier) || !estUneImage(new File(fichier))) {
      return false;
    }
    connu.setPhoto(fichier);
    return true;
  }

  /**
   * Renvoie tous les équipements du fablab.
   *
   * @return l'ensemble des équipements
   */
  @Override
  public Set<Equipement> tousLesEquipements() {
    return fablab.getEquipements();
  }

  /**
   * Renvoie les équipements d'une catégorie.
   *
   * @param categorie la catégorie recherchée
   * @return les équipements de cette catégorie, éventuellement aucun
   */
  @Override
  public Set<Equipement> equipementsCategorie(CategorieEquipement categorie) {
    Set<Equipement> resultat = new LinkedHashSet<>();
    for (Equipement equipement : fablab.getEquipements()) {
      if (equipement.getCategorie() == categorie) {
        resultat.add(equipement);
      }
    }
    return resultat;
  }

  /**
   * Recherche un équipement par son nom.
   *
   * @param nom le nom de l'équipement
   * @return l'équipement ou null s'il n'existe pas
   */
  @Override
  public Equipement equipementNom(String nom) {
    return fablab.getEquipement(nom);
  }

  /**
   * Crée un type de consommable et l'ajoute au fablab.
   *
   * @param nom le nom unique du consommable
   * @param description la description du consommable
   * @param prixExemplaire le prix d'un exemplaire
   * @param quantiteInitiale la quantité contenue dans un exemplaire
   * @param unite l'unité de mesure de la quantité
   * @param secable true si un exemplaire peut être consommé en plusieurs fois
   * @return le consommable créé ou null si un paramètre est invalide ou le nom
   *         déjà utilisé
   */
  @Override
  public Consommable creerConsommable(String nom, String description,
      double prixExemplaire, int quantiteInitiale, String unite,
      boolean secable) {
    if (estVide(nom) || description == null || !prixValide(prixExemplaire)
        || quantiteInitiale <= 0 || estVide(unite)) {
      return null;
    }
    Consommable consommable = new Consommable(nom, description, prixExemplaire,
        quantiteInitiale, unite, secable);
    if (fablab.ajouterConsommable(consommable)) {
      return consommable;
    }
    return null;
  }

  /**
   * Autorise un type de consommable pour un équipement. Un consommable déjà
   * autorisé n'est pas considéré comme une erreur.
   *
   * @param equipement l'équipement à configurer
   * @param consommable le type de consommable à autoriser
   * @return true si le consommable est autorisé, false si un paramètre est
   *         invalide
   */
  @Override
  public boolean ajouterConsommableAutorise(Equipement equipement,
      Consommable consommable) {
    Equipement connu = equipementConnu(equipement);
    if (connu == null || !fablab.existeConsommable(consommable)) {
      return false;
    }
    // Un consommable déjà autorisé n'est pas considéré comme une erreur.
    connu.ajouterConsommableAutorise(
        fablab.getConsommable(consommable.getNom()));
    return true;
  }

  /**
   * Renvoie tous les types de consommables du fablab.
   *
   * @return l'ensemble des types de consommables
   */
  @Override
  public Set<Consommable> recupererTousConsommables() {
    return fablab.getConsommables();
  }

  /**
   * Renvoie les consommables autorisés pour un équipement.
   *
   * @param equipement l'équipement concerné
   * @return les consommables autorisés ou null si l'équipement est invalide
   */
  @Override
  public Set<Consommable> recupererConsommablesEquipement(
      Equipement equipement) {
    Equipement connu = equipementConnu(equipement);
    if (connu == null) {
      return null;
    }
    return connu.getConsommablesAutorises();
  }

  /**
   * Commande des exemplaires d'un consommable et les place dans le stock.
   *
   * @param consommable le type de consommable
   * @param nbExemplaires le nombre d'exemplaires, strictement positif
   * @return true si la commande a été effectuée, false sinon
   */
  @Override
  public boolean commanderExemplairesConsommable(Consommable consommable,
      int nbExemplaires) {
    if (consommable == null) {
      return false;
    }
    // Utiliser la quantité du type enregistré, même en cas d'objet homonyme.
    Consommable connu = fablab.getConsommable(consommable.getNom());
    return fablab.ajouterExemplaires(connu, nbExemplaires);
  }

  /**
   * Dresse l'inventaire du stock disponible, réservations déduites.
   *
   * @return les quantités disponibles des exemplaires, pour chaque type de
   *         consommable
   */
  @Override
  public Map<Consommable, List<Integer>> inventaireTousConsommables() {
    Map<Consommable, List<Integer>> inventaire = new LinkedHashMap<>();
    for (Consommable consommable : fablab.getConsommables()) {
      inventaire.put(consommable, quantitesConsommable(consommable));
    }
    return inventaire;
  }

  /**
   * Renvoie les quantités disponibles des exemplaires d'un consommable,
   * réservations déduites.
   *
   * @param consommable le type de consommable
   * @return les quantités disponibles ou null si le consommable est invalide
   */
  @Override
  public List<Integer> quantitesConsommable(Consommable consommable) {
    return OutilsStock.quantitesDisponibles(fablab, consommable);
  }

  /**
   * Renvoie les tâches d'un utilisateur ou de tous les utilisateurs.
   *
   * @param emailUtilisateur l'email de l'utilisateur, null ou vide pour tous
   * @return les tâches ou null si l'utilisateur n'existe pas
   */
  @Override
  public Set<Tache> recupererToutesTaches(String emailUtilisateur) {
    boolean tous = emailUtilisateur == null || emailUtilisateur.isEmpty();
    if (!tous && fablab.getUtilisateur(emailUtilisateur) == null) {
      return null;
    }
    Set<Tache> resultat = new LinkedHashSet<>();
    for (Tache tache : fablab.getTaches()) {
      if (tous || tache.getEmailCreateur().equals(emailUtilisateur)) {
        resultat.add(tache);
      }
    }
    return resultat;
  }

  /**
   * Renvoie les tâches qui commencent dans une période, bornes incluses.
   *
   * @param emailUtilisateur l'email de l'utilisateur, null ou vide pour tous
   * @param debut le début de la période
   * @param fin la fin de la période
   * @return les tâches ou null si l'utilisateur ou la période est invalide
   */
  @Override
  public Set<Tache> recupererToutesTachesPeriode(String emailUtilisateur,
      LocalDateTime debut, LocalDateTime fin) {
    return filtrerPeriode(recupererToutesTaches(emailUtilisateur), debut, fin);
  }

  /**
   * Renvoie les tâches respectant tous les filtres activés. Le filtre « en
   * préparation » est incompatible avec les autres.
   *
   * @param emailUtilisateur l'email de l'utilisateur, null ou vide pour tous
   * @param preparationEnCours true pour ne garder que les tâches en préparation
   * @param planifiees true pour ne garder que les tâches ayant une date de
   *        début
   * @param validees true pour ne garder que les tâches payées
   * @param executees true pour ne garder que les tâches exécutées
   * @return les tâches filtrées ou null si l'utilisateur ou les filtres sont
   *         invalides
   */
  @Override
  public Set<Tache> recupererFiltresTache(String emailUtilisateur,
      boolean preparationEnCours, boolean planifiees, boolean validees,
      boolean executees) {
    if (preparationEnCours && (planifiees || validees || executees)) {
      return null;
    }
    Set<Tache> taches = recupererToutesTaches(emailUtilisateur);
    if (taches == null) {
      return null;
    }

    Set<Tache> resultat = new LinkedHashSet<>();
    for (Tache tache : taches) {
      // Si un filtre actif échoue, passer à la tâche suivante.
      if (preparationEnCours && !tache.estEnPreparation()) {
        continue;
      }
      if (planifiees && tache.getDebut() == null) {
        continue;
      }
      if (validees && !tache.isPayee()) {
        continue;
      }
      if (executees && !tache.estExecutee()) {
        continue;
      }
      resultat.add(tache);
    }
    return resultat;
  }

  /**
   * Applique les filtres aux tâches qui commencent dans une période.
   *
   * @param emailUtilisateur l'email de l'utilisateur, null ou vide pour tous
   * @param preparationEnCours true pour ne garder que les tâches en préparation
   * @param planifiees true pour ne garder que les tâches ayant une date de
   *        début
   * @param validees true pour ne garder que les tâches payées
   * @param executees true pour ne garder que les tâches exécutées
   * @param debut le début de la période
   * @param fin la fin de la période
   * @return les tâches filtrées ou null si l'utilisateur, les filtres ou la
   *         période sont invalides
   */
  @Override
  public Set<Tache> recupererFiltresTachePeriode(String emailUtilisateur,
      boolean preparationEnCours, boolean planifiees, boolean validees,
      boolean executees, LocalDateTime debut, LocalDateTime fin) {
    return filtrerPeriode(recupererFiltresTache(emailUtilisateur,
        preparationEnCours, planifiees, validees, executees), debut, fin);
  }

  /**
   * Renvoie les tâches planifiées à la date courante du fablab.
   *
   * @return les tâches du jour
   */
  @Override
  public Set<Tache> recupererTachesAujourdhui() {
    LocalDate aujourdhui = fablab.getDateCourante().toLocalDate();
    Set<Tache> resultat = new LinkedHashSet<>();
    for (Tache tache : fablab.getTaches()) {
      if (tache.getDebut() != null
          && tache.getDebut().toLocalDate().equals(aujourdhui)) {
        resultat.add(tache);
      }
    }
    return resultat;
  }

  /**
   * Exécute une tâche validée, à 5 minutes près de son heure de début. Les
   * consommables réservés sont retirés du stock et le créateur est prévenu.
   *
   * @param tache l'identifiant de la tâche
   * @return 0 en cas de succès, -1 si ce n'est pas l'heure, -2 si la tâche
   *         n'est pas finalisée, -3 si elle n'existe pas ou est déjà exécutée
   */
  @Override
  public int executerTache(int tache) {
    Tache cible = fablab.getTache(tache);
    if (cible == null || cible.estExecutee()) {
      return -3;
    }
    if (!cible.estValidee() || cible.getDebut() == null
        || !cible.tousConsommablesReserves()
        || fablab.getUtilisateur(cible.getEmailCreateur()) == null
        || equipementConnu(cible.getEquipement()) == null) {
      return -2;
    }
    // Les deux bornes sont incluses. On conserve les secondes.
    LocalDateTime maintenant = fablab.getDateCourante();
    LocalDateTime debut = cible.getDebut();
    if (maintenant.isBefore(debut.minusMinutes(TOLERANCE_MINUTES))
        || maintenant.isAfter(debut.plusMinutes(TOLERANCE_MINUTES))) {
      return -1;
    }

    // Vérifier toutes les réservations avant le premier retrait.
    // Le stock physique contient encore la part réservée par cette tâche.
    Map<Consommable, Integer> reserves = cible.getConsommablesReserves();
    for (Consommable type : reserves.keySet()) {
      int quantite = reserves.get(type);
      if (!fablab.existeConsommable(type) || quantite <= 0
          || fablab.quantiteStock(type) < quantite) {
        return -2;
      }
    }
    for (Consommable type : reserves.keySet()) {
      int quantite = reserves.get(type);
      if (!fablab.consommerStock(type, quantite)) {
        return -2;
      }
    }
    cible.executer();
    envoyerMessage("Votre tâche #" + tache + " a été exécutée.",
        cible.getEmailCreateur());
    return 0;
  }

  /**
   * Change la date et l'heure courantes du fablab.
   *
   * @param nouvelle la nouvelle date et heure
   * @return true si le changement a été effectué, false si le paramètre est
   *         null
   */
  @Override
  public boolean changerDateHeure(LocalDateTime nouvelle) {
    if (nouvelle == null) {
      return false;
    }
    fablab.setDateCourante(nouvelle);
    return true;
  }

  /**
   * Renvoie les créneaux libres d'un équipement sur les jours ouvrés d'une
   * période.
   *
   * @param equipement l'équipement concerné
   * @param debut le premier jour de la période
   * @param fin le dernier jour de la période
   * @return le début et la durée en minutes de chaque créneau, ou null si un
   *         paramètre est invalide
   */
  @Override
  public Map<LocalDateTime, Integer> disponibiliteEquipement(
      Equipement equipement, LocalDate debut, LocalDate fin) {
    Map<LocalDateTime, Integer> occupes =
        indisponibiliteEquipement(equipement, debut, fin);
    if (occupes == null) {
      return null;
    }

    Map<LocalDateTime, Integer> libres = new LinkedHashMap<>();
    for (LocalDate jour = debut; !jour.isAfter(fin); jour = jour.plusDays(1)) {
      if (!OutilsPlanning.estJourOuvre(jour)) {
        continue;
      }

      LocalDateTime curseur = jour.atTime(OutilsPlanning.HEURE_DEBUT);
      LocalDateTime fermeture = jour.atTime(OutilsPlanning.HEURE_FIN);

      for (LocalDateTime depart : occupes.keySet()) {
        if (!depart.toLocalDate().equals(jour)) {
          continue;
        }

        // L'intervalle avant la prochaine réservation est libre.
        int duree = (int) ChronoUnit.MINUTES.between(curseur, depart);
        if (duree > 0) {
          libres.put(curseur, duree);
        }
        int dureeReservation = occupes.get(depart);
        curseur = depart.plusMinutes(dureeReservation);
      }

      // Ajouter le temps restant après la dernière réservation.
      int reste = (int) ChronoUnit.MINUTES.between(curseur, fermeture);
      if (reste > 0) {
        libres.put(curseur, reste);
      }
    }
    return libres;
  }


  /**
   * Renvoie les créneaux réservés d'un équipement sur les jours ouvrés d'une
   * période.
   *
   * @param equipement l'équipement concerné
   * @param debut le premier jour de la période
   * @param fin le dernier jour de la période
   * @return le début et la durée en minutes de chaque créneau, ou null si un
   *         paramètre est invalide
   */
  @Override
  public Map<LocalDateTime, Integer> indisponibiliteEquipement(
      Equipement equipement, LocalDate debut, LocalDate fin) {
    if (equipementConnu(equipement) == null
        || !OutilsPlanning.periodeValide(debut, fin)) {
      return null;
    }

    Map<LocalDateTime, Integer> occupes = new LinkedHashMap<>();
    LocalDateTime precedent = null;

    // Les tâches sont déjà triées par date de début.
    for (Tache tache : OutilsPlanning.tachesPlanifiees(fablab, equipement)) {
      LocalDateTime depart = tache.getDebut();
      LocalDate jour = depart.toLocalDate();
      if (jour.isBefore(debut) || jour.isAfter(fin)
          || !OutilsPlanning.estJourOuvre(jour)
          || tache.getEtat() == EtatTache.ABANDONNE) {
        continue;
      }

      int duree =
          OutilsPlanning.minutesOccupeesJour(depart, tache.getDuree(), jour);
      if (duree <= 0) {
        continue;
      }
      if (depart.toLocalTime().isBefore(OutilsPlanning.HEURE_DEBUT)) {
        depart = jour.atTime(OutilsPlanning.HEURE_DEBUT);
      }

      // Fusionner les chevauchements pour éviter de compter deux fois une
      // minute.
      if (precedent != null && OutilsPlanning.chevauche(precedent,
          occupes.get(precedent), depart, duree)) {
        int total = (int) ChronoUnit.MINUTES.between(precedent,
            depart.plusMinutes(duree));
        occupes.put(precedent, Math.max(occupes.get(precedent), total));
      } else {
        occupes.put(depart, duree);
        precedent = depart;
      }
    }
    return occupes;
  }

  /**
   * Envoie un message à un utilisateur.
   *
   * @param message le contenu du message
   * @param emailUtilisateur l'email du destinataire
   * @return true si le message a été envoyé, false si le message est vide ou
   *         l'utilisateur inconnu
   */
  @Override
  public boolean envoyerMessage(String message, String emailUtilisateur) {
    Utilisateur utilisateur = fablab.getUtilisateur(emailUtilisateur);
    if (estVide(message) || utilisateur == null) {
      return false;
    }
    utilisateur.getMessages()
        .add(new Message(Gestionnaire.NOM, emailUtilisateur, message));
    return true;
  }

  /**
   * Envoie un message à tous les utilisateurs.
   *
   * @param message le contenu du message
   * @return true si le message a été diffusé, false s'il est vide
   */
  @Override
  public boolean diffuserMessage(String message) {
    if (estVide(message)) {
      return false;
    }
    for (Utilisateur utilisateur : fablab.getUtilisateurs()) {
      envoyerMessage(message, utilisateur.getEmail());
    }
    return true;
  }

  /**
   * Renvoie les messages non lus du gestionnaire, du plus ancien au plus
   * récent, et les marque comme lus.
   *
   * @return les messages non lus
   */
  @Override
  public List<Message> recupererMessagesNonLus() {
    return fablab.getGestionnaire().recupererMessagesNonLus();
  }

  /**
   * Renvoie les messages déjà lus du gestionnaire, du plus ancien au plus
   * récent.
   *
   * @return les messages lus
   */
  @Override
  public List<Message> recupererMessagesLus() {
    return fablab.getGestionnaire().recupererMessagesLus();
  }

  /**
   * Calcule le taux d'occupation d'un équipement sur les jours ouvrés d'une
   * période, entre 9h et 18h.
   *
   * @param equipement l'équipement concerné
   * @param debut le premier jour de la période
   * @param fin le dernier jour de la période
   * @return le pourcentage arrondi à l'entier, 0 sans jour ouvré, -1 si un
   *         paramètre est invalide
   */
  @Override
  public int tauxOccupationMoyen(Equipement equipement, LocalDate debut,
      LocalDate fin) {
    Map<LocalDateTime, Integer> occupes =
        indisponibiliteEquipement(equipement, debut, fin);
    if (occupes == null) {
      return -1;
    }
    int jours = OutilsPlanning.nombreJoursOuvres(debut, fin);
    if (jours == 0) {
      return 0;
    }
    int minutes = 0;
    for (int duree : occupes.values()) {
      minutes += duree;
    }
    return (int) Math
        .round(minutes * 100.0 / (jours * OutilsPlanning.MINUTES_JOURNEE));
  }

  /**
   * Compte les tâches exécutées sur un équipement pendant une période.
   *
   * @param equipement l'équipement concerné
   * @param debut le premier jour de la période
   * @param fin le dernier jour de la période
   * @return le nombre de tâches ou -1 si un paramètre est invalide
   */
  @Override
  public int nombreTachesExecutees(Equipement equipement, LocalDate debut,
      LocalDate fin) {
    if (equipementConnu(equipement) == null
        || !OutilsPlanning.periodeValide(debut, fin)) {
      return -1;
    }
    int nombre = 0;
    for (Tache tache : OutilsPlanning.tachesPlanifiees(fablab, equipement)) {
      LocalDate jour = tache.getDebut().toLocalDate();
      if (tache.estExecutee() && !jour.isBefore(debut) && !jour.isAfter(fin)) {
        nombre++;
      }
    }
    return nombre;
  }

  /**
   * Renvoie l'équipement enregistré dans le fablab correspondant à celui donné.
   *
   * @param equipement l'équipement cherché
   * @return l'équipement enregistré ou null s'il n'est pas valide
   */
  private Equipement equipementConnu(Equipement equipement) {
    if (equipement == null) {
      return null;
    }
    return fablab.getEquipement(equipement.getNom());
  }

  /**
   * Ne garde que les tâches qui commencent dans la période (bornes incluses).
   *
   * @param taches les tâches à filtrer (peut être null)
   * @param debut le début de la période
   * @param fin la fin de la période
   * @return les tâches filtrées ou null si les tâches ou la période sont
   *         invalides
   */
  private static Set<Tache> filtrerPeriode(Set<Tache> taches,
      LocalDateTime debut, LocalDateTime fin) {
    if (taches == null || debut == null || fin == null || debut.isAfter(fin)) {
      return null;
    }

    Set<Tache> resultat = new LinkedHashSet<>();
    for (Tache tache : taches) {
      LocalDateTime date = tache.getDebut();
      if (date != null && !date.isBefore(debut) && !date.isAfter(fin)) {
        resultat.add(tache);
      }
    }
    return resultat;
  }

  /**
   * Indique si un texte est absent ou ne contient que des espaces.
   *
   * @param texte le texte à tester
   * @return true si le texte est vide
   */
  private static boolean estVide(String texte) {
    return texte == null || texte.trim().isEmpty();
  }

  /**
   * Indique si un prix est un nombre fini positif ou nul.
   *
   * @param prix le prix à tester
   * @return true si le prix est valide
   */
  private static boolean prixValide(double prix) {
    return Double.isFinite(prix) && prix >= 0;
  }

  /**
   * Indique si un fichier existe et contient une image lisible.
   *
   * @param fichier le fichier à tester
   * @return true si le fichier est une image
   */
  private static boolean estUneImage(File fichier) {
    try {
      return fichier.isFile() && ImageIO.read(fichier) != null;
    } catch (IOException e) {
      return false;
    }
  }
}
