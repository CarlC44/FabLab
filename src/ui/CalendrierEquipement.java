package ui;

import com.calendarfx.model.Calendar;
import com.calendarfx.model.CalendarSource;
import com.calendarfx.model.Entry;
import com.calendarfx.model.Interval;
import com.calendarfx.view.CalendarView;
import com.calendarfx.view.DayViewBase;
import com.calendarfx.view.DetailedDayView;
import com.calendarfx.view.DetailedWeekView;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/**
 * Composant graphique qui gère et affiche le calendrier des équipements et des
 * tâches associées. Chaque équipement possède son calendrier propre auquel on
 * rattache les tâches utilisant cet équipement.<br />
 * <br />
 * Ce composant utilise la librairie CalendarFX. Versions requises pour
 * fonctionner :
 * <ul>
 * <li>Java : 21 (ou supérieur)</li>
 * <li>JavaFX : 23.0.2</li>
 * <li>Calendar FX : 12.2.0</li>
 * </ul>
 *
 * @author Eric Cariou
 */
public class CalendrierEquipement {

  /**
   * Le composant calendrier pour JavaFX.
   */
  private CalendarView calView;

  /**
   * La source des calendriers affichés dans le composant graphique.
   */
  private CalendarSource calSource;

  /**
   * Associe un nom d'équipement au calendrier qui lui est attribué.
   */
  private Map<String, Calendar<?>> calendriersEquipements;

  /**
   * Sert à compter le nombre d'équipements pour mettre un style par défaut
   * différent à chaque calendrier affiché.
   */
  int compteurEquipements;

  /**
   * Associe un numéro de tâche avec les informations associées à une tâche par
   * rapport à leur affichage dans le calendrier.
   */
  private Map<Integer, EntreeTache> entreesCalendrier;

  /**
   * Ajoute un équipement dans les calendriers. Cela crée un nouvel élément dans
   * la section "calendriers" de la fenêtre. Cet équipement aura son calendrier
   * propre.
   *
   * @param nomEquipement le nom (unique) de l'équipement à ajouter
   */
  public void ajouterEquipement(String nomEquipement) {

    Calendar.Style[] styles = Calendar.Style.values();

    Calendar<?> cal = new Calendar<>(nomEquipement);
    cal.setReadOnly(true);

    cal.setStyle(styles[this.compteurEquipements % styles.length]);

    this.calSource.getCalendars().add(cal);

    this.calendriersEquipements.put(nomEquipement, cal);

    this.compteurEquipements++;

    // Il y a maintenant au moins un calendrier ajouté.
    // On précise que le premier de la liste est celui par défaut.
    // Cela permet de désactiver la popup d'alerte quand on double-clique
    // sur la fenêtre : celui par défaut étant désactivé, on ne peut pas
    // ajouter une entrée par double-clic. Si on ne fait pas ça, il cherche
    // parmi tous les calendriers celui qui peut être éditable et comme il
    // n'en trouve aucun, il affiche la popup d'alerte.
    this.calView.setDefaultCalendarProvider(
        control -> this.calSource.getCalendars().get(0));
  }

  /**
   * Ajoute une tâche dans l'affichage du calendrier d'un équipement.
   *
   * @param tache le numéro (unique) de la tâche
   * @param nomTache le nom de la tâche
   * @param nomUtilisateur le nom de l'utilisateur qui a créé la tâche
   * @param equipement le nom de l'équipement associé à la tâceh
   * @param date la date et l'heure de début de la tâche
   * @param duree la durée de la tâche en minutes
   * @param description texte (jusqu'à plusieurs lignes) qui décrit la tâche
   */
  public void ajouterTache(int tache, String nomTache, String nomUtilisateur,
      String equipement, LocalDateTime date, int duree, String description) {

    Calendar<?> cal = this.calendriersEquipements.get(equipement);
    if (cal == null) {
      return;
    }

    Interval interval = new Interval(date.toLocalDate(), date.toLocalTime(),
        date.toLocalDate(), date.toLocalTime().plusMinutes(duree));

    EntreeTache entreeTache = new EntreeTache(tache, nomTache, equipement, date,
        duree, nomUtilisateur, description);

    Entry<EntreeTache> entreeCal =
        new Entry<>(nomTache + "\npour " + nomUtilisateur, interval);
    entreeCal.setUserObject(entreeTache);
    cal.addEntry(entreeCal);

    entreeTache.entreeCal = entreeCal;

    this.entreesCalendrier.put(tache, entreeTache);
  }

  /**
   * Déplace temporellement une tâche qui était déjà présente dans un
   * calendrier.
   *
   * @param tache l'identifiant (unique) de la tâche
   * @param nouvelleDate la nouvelle date et nouvelle heure de la tâche
   */
  public void deplacerTache(int tache, LocalDateTime nouvelleDate) {
    EntreeTache entreeTache = this.entreesCalendrier.get(tache);
    if (entreeTache == null) {
      return;
    }

    Entry<EntreeTache> entreeCal = entreeTache.entreeCal;

    entreeCal.changeStartDate(nouvelleDate.toLocalDate());
    entreeCal.changeEndDate(nouvelleDate.toLocalDate());
    entreeCal.changeStartTime(nouvelleDate.toLocalTime());
    entreeCal.changeEndTime(
        nouvelleDate.toLocalTime().plusMinutes(entreeTache.duree));
  }

  /**
   * Supprime une tâche de l'affichage de son calendrier.
   *
   * @param tache l'identifiant de la tâche à supprimer
   */
  public void supprimerTache(int tache) {
    EntreeTache entreeTache = this.entreesCalendrier.get(tache);

    if (entreeTache == null) {
      return;
    }

    Entry<EntreeTache> entreeCal = entreeTache.entreeCal;

    this.entreesCalendrier.remove(tache);

    Calendar<?> calendrier =
        this.calendriersEquipements.get(entreeTache.equipement);

    if (calendrier == null) {
      return;
    }

    calendrier.removeEntry(entreeCal);
  }

  /**
   * Change la date et l'heure courante dans l'affichage du calendrier.
   *
   * @param courante la nouvelle date et la nouvelle heure courante
   */
  public void changerDateHeure(LocalDateTime courante) {
    this.changerDateHeure(courante.toLocalDate(), courante.toLocalTime());
  }

  /**
   * Change la date et l'heure courante dans l'affichage du calendrier.
   *
   * @param date la nouvelle date courante
   * @param heure la nouvelle heure courante
   */
  public void changerDateHeure(LocalDate date, LocalTime heure) {
    this.calView.setToday(date);
    this.calView.setTime(heure);
    this.calView.getWeekPage().getDetailedWeekView().setDate(date);
    this.calView.getWeekPage().getDetailedWeekView().refreshData();
  }

  /**
   * Affiche la fenêtre du calendrier.
   *
   * @param largeur la largeur initiale de la fenêtre
   * @param hauteur la hauteur initiale de la fenêtre
   * @param stage la fenêtre JavaFX de l'application
   */
  public void afficherFenetre(int largeur, int hauteur, Stage stage) {

    // Composant graphique CalendarFX
    this.calView = new CalendarView();
    this.calView.getCalendarSources().clear();
    this.calView.setShowAddCalendarButton(false);
    this.calView.showWeekPage();

    this.calSource = new CalendarSource("Équipements");
    this.calView.getCalendarSources().add(this.calSource);

    this.calView.setToday(LocalDate.now());
    this.calView.setTime(LocalTime.now());

    this.calView.setStartTime(LocalTime.of(9, 0));
    this.calView.setEndTime(LocalTime.of(18, 0));

    DetailedDayView dayView = this.calView.getDayPage().getDetailedDayView();
    dayView.setStartTime(LocalTime.of(9, 0));
    dayView.setEndTime(LocalTime.of(18, 0));
    dayView.setEarlyLateHoursStrategy(
        DayViewBase.EarlyLateHoursStrategy.SHOW_COMPRESSED);
    dayView.setHourHeightCompressed(5);

    DetailedWeekView weekView =
        this.calView.getWeekPage().getDetailedWeekView();
    weekView.setStartTime(LocalTime.of(9, 0));
    weekView.setEndTime(LocalTime.of(18, 0));
    weekView.setEarlyLateHoursStrategy(
        DayViewBase.EarlyLateHoursStrategy.SHOW_COMPRESSED);
    weekView.setHourHeightCompressed(5);

    Scene scene = new Scene(this.calView, largeur, hauteur);

    stage.setTitle("Calendrier d'utilisation des équipements");
    stage.setScene(scene);
    stage.show();

    // remplace l'affichage par défaut par une popup d'information
    // quand on double-clique sur une entrée dans un calendrier
    this.calView.setEntryDetailsCallback(param -> {

      Object objet = param.getEntry().getUserObject();

      if (objet instanceof EntreeTache donnees) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        DateTimeFormatter format =
            DateTimeFormatter.ofPattern("d MMMM yyyy 'à' HH:mm", Locale.FRENCH);
        String date = donnees.date.format(format);

        alert.setTitle("Détails de la tâche");
        alert.setHeaderText("Tache : " + donnees.nomTache + "\nUtilisateur : "
            + donnees.nomUtilisateur);
        alert.setContentText("Le " + date + "\nDurée : " + donnees.duree
            + " mn\n\n" + donnees.description);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

        alert.showAndWait();
      }

      return null;
    });

    // désactive le bouton "calendriers" pour afficher toujours
    // le panneau des calendriers à gauche
    this.calView.setShowSourceTray(true);
    this.calView.setShowSourceTrayButton(false);

  }

  /**
   * Constructeur de la fenêtre d'affichage des calendriers des équipements.
   */
  public CalendrierEquipement() {
    this.calendriersEquipements = new HashMap<>();
    this.entreesCalendrier = new HashMap<>();
    this.compteurEquipements = 0;
  }

  /**
   * Classe interne utilisée pour faciliter la gestion de l'affichage des tâches
   * dans les calendriers.
   */
  private static class EntreeTache {

    @SuppressWarnings("unused")
    int tache;

    String nomTache;

    String equipement;

    LocalDateTime date;

    int duree;

    String nomUtilisateur;

    String description;

    Entry<EntreeTache> entreeCal;

    public EntreeTache(int tache, String nomTache, String equipement,
        LocalDateTime date, int duree, String nomUtilisateur,
        String description) {
      super();
      this.tache = tache;
      this.nomTache = nomTache;
      this.duree = duree;
      this.equipement = equipement;
      this.date = date;
      this.nomUtilisateur = nomUtilisateur;
      this.description = description;
    }
  }

}
