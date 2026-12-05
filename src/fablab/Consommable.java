package fablab;

import java.io.Serializable;
import java.util.Objects;

/**
 * Représente un type de consommable.
 */
public class Consommable implements Serializable {
  /**
   * Identifiant de sérialisation.
   */
  private static final long serialVersionUID = 1L;
  /**
   * Nom du consommable.
   */
  private String nom;
  /**
   * Descriptio du consommable.
   */
  private String description;
  /**
   * Prix du consommable.
   */
  private double prixExemplaire;
  /**
   * Quantite initiale du consommable.
   */
  private int quantiteInitiale;
  /**
   * Unité du consommable.
   */
  private String unite;
  /**
   * Capacité du consommable à être sécable ou pas.
   */
  private boolean secable;

  /**
   * Créer un consommable avec toutes les informations.
   *
   * @param nom le nom du consommable
   * @param description la description du consommable
   * @param prixExemplaire le prix du consommable
   * @param quantiteInitiale la quantité initiale du consommable
   * @param unite l'unité du consommable
   * @param secable la sécabilité du consommable
   */
  public Consommable(String nom, String description, double prixExemplaire,
      int quantiteInitiale, String unite, boolean secable) {
    super();
    this.nom = nom;
    this.description = description;
    this.prixExemplaire = prixExemplaire;
    this.quantiteInitiale = quantiteInitiale;
    this.unite = unite;
    this.secable = secable;
  }

  /**
   * Renvoie le nom du consommable.
   *
   * @return le nom du consommable
   */
  public String getNom() {
    return nom;
  }

  /**
   * Renvoie la description du consommable.
   *
   * @return la description du consommable
   */
  public String getDescription() {
    return description;
  }

  /**
   * Renvoie le prix du consommable.
   *
   * @return le prix du consommable
   */
  public double getPrixExemplaire() {
    return prixExemplaire;
  }

  /**
   * Renvoie la quantité initiale du consommable.
   *
   * @return la quantité initiale du consommable
   */
  public int getQuantiteInitiale() {
    return quantiteInitiale;
  }

  /**
   * Renvoie l'unité du consommable.
   *
   * @return l'unité du consommable
   */
  public String getUnite() {
    return unite;
  }

  /**
   * Renvoie Vrai si le consommable est sécable.
   *
   * @return true si le consommable est sécable sinon faux
   */
  public boolean isSecable() {
    return secable;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (!(obj instanceof Consommable)) {
      return false;
    }
    Consommable autre = (Consommable) obj;
    return Objects.equals(nom, autre.nom);
  }

  @Override
  public int hashCode() {
    return Objects.hash(nom);
  }

  @Override
  public String toString() {
    return nom;
  }
}


