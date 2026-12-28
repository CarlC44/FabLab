package fablab;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Représente un équipement.
 */
public class Equipement implements Serializable {
  /**
   * Id de serialisation.
   */
  private static final long serialVersionUID = 1L;
  /**
   * Nom de l'equipement.
   */
  private String nom;
  /**
   * Description de l'equipement.
   */
  private String description;
  /**
   * Categorie de l'equipement.
   */
  private CategorieEquipement categorie;
  /**
   * Le prix de l'équipement.
   */
  private double prixHoraire;
  /**
   * Le chemin pour la photo.
   */
  private String photo;
  /**
   * Ensemble des consommables.
   */
  private Set<Consommable> consommablesAutorises;

  /**
   * Création d'un equipement.
   *
   * @param nom de l'equipement
   * @param description de l'equipement
   * @param categorie de l'equipement
   * @param prixHoraire du cout de l'equipement
   */
  public Equipement(String nom, String description,
      CategorieEquipement categorie, double prixHoraire) {

    this.nom = nom;
    this.description = description;
    this.categorie = categorie;
    this.prixHoraire = prixHoraire;

    this.consommablesAutorises = new HashSet<>();
  }

  /**
   * Avoir le nom de l'equipement.
   *
   * @return le nom
   */

  public String getNom() {
    return nom;
  }

  /**
   * Recupere la description de l'éequipement.
   *
   * @return la description
   */

  public String getDescription() {
    return description;
  }

  /**
   * Recupere la categorie de l'equipement.
   *
   * @return la categorie
   */
  public CategorieEquipement getCategorie() {
    return categorie;
  }

  /**
   * Recupere le prix de l'equipement.
   *
   * @return le prix
   */

  public double getPrixHoraire() {
    return prixHoraire;
  }

  /**
   * Recupere le chemin de la photo.
   *
   * @return le chemin
   */

  public String getPhoto() {
    return photo;
  }

  /**
   * Ajouter une photo.
   *
   * @param photo chemin de la photo
   */

  public void setPhoto(String photo) {
    this.photo = photo;
  }

  /**
   * L'ensemble des consommables autoriser.
   *
   * @return les consommables
   */

  public Set<Consommable> getConsommablesAutorises() {
    return new HashSet<>(consommablesAutorises);
  }

  /**
   * Ajoute un consommable a l'ensemble.
   *
   * @param consommable a ajouter
   * @return vrai si il est ajouter
   */

  public boolean ajouterConsommableAutorise(Consommable consommable) {

    return consommablesAutorises.add(consommable);
  }

  /**
   * Comapre l'equipement avec un objet.
   *
   * @param obj objet az comparer
   * @return true si l'equipement sont pareil
   */

  @Override
  public boolean equals(Object obj) {

    if (this == obj) {
      return true;
    }

    if (!(obj instanceof Equipement)) {
      return false;
    }

    Equipement autre = (Equipement) obj;

    return Objects.equals(nom, autre.nom);
  }

  /**
   * Retourne le code de hachage de l'equipement.
   *
   * @return code de hachage
   */

  @Override
  public int hashCode() {
    return Objects.hash(nom);
  }

  @Override
  public String toString() {
    return nom;
  }
}
