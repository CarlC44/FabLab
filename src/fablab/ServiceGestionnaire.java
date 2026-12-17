package fablab;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Façade des services offerts au gestionnaire.
 * <p>
 * Chaque méthode délègue à l'état partagé du fablab ({@link Fablab}), qui
 * contient la logique métier. Cette façade existe parce que
 * {@link InterUtilisateur} et {@link InterGestionnaire} déclarent des méthodes
 * de messages de même signature avec des sens différents : il faut donc deux
 * classes d'entrée distinctes, mais un seul état partagé.
 */
public class ServiceGestionnaire implements InterGestionnaire {
  /**
   * État partagé du fablab, commun aux deux façades.
   */
  private final Fablab fablab;

  /**
   * Crée la façade sur un état de fablab partagé.
   *
   * @param fablab l'état partagé du fablab
   */
  public ServiceGestionnaire(Fablab fablab) {
    this.fablab = fablab;
  }

  @Override
  public Equipement creerEquipement(String nom, String description,
      CategorieEquipement categorie, double prixHoraire) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean ajouterPhotoEquipement(Equipement equipement, String fichier) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public Set<Equipement> tousLesEquipements() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Set<Equipement> equipementsCategorie(CategorieEquipement categorie) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Equipement equipementNom(String nom) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Consommable creerConsommable(String nom, String description,
      double prixExemplaire, int quantiteInitiale, String unite,
      boolean secable) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean ajouterConsommableAutorise(Equipement equipement,
      Consommable consommable) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public Set<Consommable> recupererTousConsommables() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Set<Consommable> recupererConsommablesEquipement(
      Equipement equipement) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean commanderExemplairesConsommable(Consommable consommable,
      int nbExemplaires) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public Map<Consommable, List<Integer>> inventaireTousConsommables() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public List<Integer> quantitesConsommable(Consommable consommable) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Set<Tache> recupererToutesTaches(String emailUtilisateur) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Set<Tache> recupererToutesTachesPeriode(String emailUtilisateur,
      LocalDateTime debut, LocalDateTime fin) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Set<Tache> recupererFiltresTache(String emailUtilisateur,
      boolean preparationEnCours, boolean planifiees, boolean validees,
      boolean executees) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Set<Tache> recupererFiltresTachePeriode(String emailUtilisateur,
      boolean preparationEnCours, boolean planifiees, boolean validees,
      boolean executees, LocalDateTime debut, LocalDateTime fin) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Set<Tache> recupererTachesAujourdhui() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int executerTache(int tache) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public boolean changerDateHeure(LocalDateTime nouvelle) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public Map<LocalDateTime, Integer> disponibiliteEquipement(
      Equipement equipement, LocalDate debut, LocalDate fin) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Map<LocalDateTime, Integer> indisponibiliteEquipement(
      Equipement equipement, LocalDate debut, LocalDate fin) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean envoyerMessage(String message, String emailUtilisateur) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public boolean diffuserMessage(String message) {
    // TODO Auto-generated method stub
    return false;
  }

  @Override
  public List<Message> recupererMessagesNonLus() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public List<Message> recupererMessagesLus() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int tauxOccupationMoyen(Equipement equipement, LocalDate debut,
      LocalDate fin) {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public int nombreTachesExecutees(Equipement equipement, LocalDate debut,
      LocalDate fin) {
    // TODO Auto-generated method stub
    return 0;
  }

}
