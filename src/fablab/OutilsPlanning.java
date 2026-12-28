package fablab;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Outils de calcul sur le planning des équipements : un équipement est
 * réservable du lundi au vendredi, de 9h à 18h, toute l'année.
 */
public final class OutilsPlanning {

  /**
   * Heure d'ouverture.
   */
  public static final LocalTime HEURE_DEBUT = LocalTime.of(9, 0);

  /**
   * Heure de fermeture.
   */
  public static final LocalTime HEURE_FIN = LocalTime.of(18, 0);

  /**
   * Nombre de minutes réservables.
   */
  public static final int MINUTES_JOURNEE = 540;

  private OutilsPlanning() {}

  /**
   * Indique si un jour est ouvré.
   *
   * @param jour le jour à tester
   * @return true si le jour est ouvré
   */
  public static boolean estJourOuvre(LocalDate jour) {
    DayOfWeek semaine = jour.getDayOfWeek();
    return semaine != DayOfWeek.SATURDAY && semaine != DayOfWeek.SUNDAY;
  }

  /**
   * Indique si une période de jours est valide.
   *
   * @param debut le premier jour de la période
   * @param fin le dernier jour de la période
   * @return true si la période est valide
   */
  public static boolean periodeValide(LocalDate debut, LocalDate fin) {
    return debut != null && fin != null && !debut.isAfter(fin);
  }

  /**
   * Compte les jours d'une période (inclu).
   *
   * @param debut le premier jour de la période
   * @param fin le dernier jour de la période
   * @return le nombre de jours ou 0 si période invalide
   */
  public static int nombreJoursOuvres(LocalDate debut, LocalDate fin) {
    if (!periodeValide(debut, fin)) {
      return 0;
    }
    int nombre = 0;
    for (LocalDate jour = debut; !jour.isAfter(fin); jour = jour.plusDays(1)) {
      if (estJourOuvre(jour)) {
        nombre++;
      }
    }
    return nombre;
  }

  /**
   * Calcule le nombre de minutes d'un créneau du jour donné.
   *
   * @param debut le début du créneau
   * @param duree la durée du créneau en minutes
   * @param jour le jour
   * @return le nombre de minutes du créneau entre 9h et 18h ce jour-là
   */
  public static int minutesOccupeesJour(LocalDateTime debut, int duree,
      LocalDate jour) {
    LocalDateTime ouverture = jour.atTime(HEURE_DEBUT);
    LocalDateTime fermeture = jour.atTime(HEURE_FIN);
    LocalDateTime commence = debut.isAfter(ouverture) ? debut : ouverture;
    LocalDateTime fin = debut.plusMinutes(duree);
    LocalDateTime termine = fin.isBefore(fermeture) ? fin : fermeture;
    if (!termine.isAfter(commence)) {
      return 0;
    }
    return (int) Duration.between(commence, termine).toMinutes();
  }

  /**
   * Indique si un créneau passe dans une journée (9h-18h).
   *
   * @param debut le début du créneau
   * @param duree la durée du créneau en minutes
   * @return true si le créneau est dans les horaires d'ouverture
   */
  public static boolean creneauDansHoraires(LocalDateTime debut, int duree) {
    LocalDateTime fin = debut.plusMinutes(duree);
    LocalDate jour = debut.toLocalDate();
    return !debut.isBefore(jour.atTime(HEURE_DEBUT))
        && !fin.isAfter(jour.atTime(HEURE_FIN));
  }

  /**
   * Indique si deux créneaux se chevauchent.
   *
   * @param debut1 le début du premier créneau
   * @param duree1 la durée du premier créneau en minutes
   * @param debut2 le début du second créneau
   * @param duree2 la durée du second créneau en minutes
   * @return true s'ils se chevauchent
   */
  public static boolean chevauche(LocalDateTime debut1, int duree1,
      LocalDateTime debut2, int duree2) {
    LocalDateTime fin1 = debut1.plusMinutes(duree1);
    LocalDateTime fin2 = debut2.plusMinutes(duree2);
    return debut1.isBefore(fin2) && debut2.isBefore(fin1);
  }

  /**
   * Renvoie les tâches planifiées d'un équipement (ancien puis récent).
   * Une tâche est planifiée dès qu'elle a une date de début,
   *
   * @param fablab les données du fablab
   * @param equipement l'équipement concerné
   * @return une nouvelle liste de tâches triée par date de début
   */
  public static List<Tache> tachesPlanifiees(Fablab fablab,
      Equipement equipement) {
    List<Tache> resultat = new ArrayList<>();
    for (Tache tache : fablab.getTaches()) {
      if (tache.getDebut() != null
          && tache.getEquipement().equals(equipement)) {
        resultat.add(tache);
      }
    }
    resultat.sort(Comparator.comparing(Tache::getDebut));
    return resultat;
  }
}
