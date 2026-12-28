package fablab;

import java.io.Serializable;

/**
 * Represente un exemplaire de consommable.
 */

public class ExemplaireConsommable implements Serializable {

  /**
   * Id de serialization.
   */

  private static final long serialVersionUID = 1L;

  /**
   * Un type de consommable.
   */

  private Consommable type;

  /**
   * La quantiter de consommable disponible.
   */
  private int quantiteDisponible;

  /**
   * Cree un exemplaire de consommable + quantiter.
   *
   * @param type de consommable
   */

  public ExemplaireConsommable(Consommable type) {

    this.type = type;
    this.quantiteDisponible = type.getQuantiteInitiale();
  }

  /**
   * Recupere le type de consommable.
   *
   * @return le type
   */

  public Consommable getType() {
    return type;
  }

  /**
   * Recupere la quantiter disponible de consommable.
   *
   * @return la quantiter disponible
   */

  public int getQuantiteDisponible() {
    if (quantiteDisponible < 0) {
      return 0;
    }
    return quantiteDisponible;
  }

  /**
   * Retire la quantité utuiliser.
   *
   * @param quantite disponible
   * @return true si la quantité a été retirée
   */

  public boolean retirerQuantite(int quantite) {
    if (quantite <= 0 || quantite > quantiteDisponible) {
      return false;
    }
    quantiteDisponible -= quantite;
    return true;
  }

  /**
   * Test si il la quantiter disponible est vide.
   *
   * @return vrai si la quantiter est inferrieur a 0 du coup vide
   */

  public boolean estVide() {
    return quantiteDisponible <= 0;
  }
}
