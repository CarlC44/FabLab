package ui;

import fablab.Equipement;
import fablab.Fablab;
import fablab.Tache;
import fablab.Utilisateur;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Maintient le calendrier en accord avec les données du fablab..
 */
public class SynchroCalendrier {

  /**
   * Nombre maximal de caractères du titre d'une tâche dans le calendrier.
   */
  private static final int LONGUEUR_TITRE = 30;

  /**
   * Les données du fablab.
   */
  private Fablab fablab;

  /**
   * Le calendrier graphique.
   */
  private CalendrierEquipement calendrier;

  /**
   * Noms des équipements déjà ajoutés au calendrier.
   */
  private Set<String> equipementsAffiches;

  /**
   * Identifiants des tâches actuellement affichées dans le calendrier.
   */
  private Set<Integer> tachesAffichees;

  /**
   * Crée la synchronisation entre le fablab et un calendrier.
   *
   * @param fablab les données du fablab
   * @param calendrier le calendrier graphique à tenir à jour
   */
  public SynchroCalendrier(Fablab fablab, CalendrierEquipement calendrier) {
    this.fablab = fablab;
    this.calendrier = calendrier;
    this.equipementsAffiches = new HashSet<>();
    this.tachesAffichees = new HashSet<>();
  }

  /**
   * Ajoute un équipement au calendrier s'il n'y est pas déjà.
   *
   * @param equipement l'équipement à ajouter
   */
  public void ajouterEquipement(Equipement equipement) {
    if (equipementsAffiches.add(equipement.getNom())) {
      calendrier.ajouterEquipement(equipement.getNom());
    }
  }

  /**
   * Affiche une tâche planifiée dans le calendrier. Si la tâche y était déjà,
   * son ancienne version est retirée avant d'ajouter la nouvelle.
   * Une tâche sans date de début n'est pas affichée.
   *
   * @param tache la tâche à afficher
   */
  public void afficherTache(Tache tache) {
    if (tache.getDebut() == null) {
      return;
    }
    ajouterEquipement(tache.getEquipement());
    retirerTache(tache.getIdentifiant());
    String description = tache.getDescription();
    String titre = description.length() > LONGUEUR_TITRE
        ? description.substring(0, LONGUEUR_TITRE) + "..."
        : description;
    calendrier.ajouterTache(tache.getIdentifiant(), titre,
        nomUtilisateur(tache), tache.getEquipement().getNom(),
        tache.getDebut(), tache.getDuree(), description);
    tachesAffichees.add(tache.getIdentifiant());
  }

  /**
   * Retire une tâche du calendrier si elle y est affichée.
   *
   * @param identifiant l'identifiant de la tâche
   */
  public void retirerTache(int identifiant) {
    if (tachesAffichees.remove(identifiant)) {
      calendrier.supprimerTache(identifiant);
    }
  }

  /**
   * Change la date et l'heure courantes affichées par le calendrier.
   *
   * @param date la nouvelle date et heure courantes
   */
  public void changerDateHeure(LocalDateTime date) {
    calendrier.changerDateHeure(date);
  }

  /**
   * Reconstruit l'affichage à partir des données du fablab.
   */
  public void recharger() {
    for (Integer identifiant : new HashSet<>(tachesAffichees)) {
      retirerTache(identifiant);
    }
    for (Equipement equipement : fablab.getEquipements()) {
      ajouterEquipement(equipement);
    }
    for (Tache tache : fablab.getTaches()) {
      afficherTache(tache);
    }
    changerDateHeure(fablab.getDateCourante());
  }

  /**
   * Renvoie le nom à afficher pour le créateur d'une tâche.
   *
   * @param tache la tâche
   * @return "Prénom Nom" ou l'email si l'utilisateur est inconnu
   */
  private String nomUtilisateur(Tache tache) {
    Utilisateur utilisateur = fablab.getUtilisateur(tache.getEmailCreateur());
    if (utilisateur == null) {
      return tache.getEmailCreateur();
    }
    return utilisateur.getInformations().getPrenom() + " "
        + utilisateur.getInformations().getNom();
  }
}
