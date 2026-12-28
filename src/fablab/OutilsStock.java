package fablab;

import java.util.ArrayList;
import java.util.List;

/**
 * Outils de consultation du stock.
 */
public final class OutilsStock {

  /**
   * Classe utilitaire => pas instanciée.
   */
  private OutilsStock() {}

  /**
   * Renvoie les quantités réellement (pas réservé)disponibles pour
   * chaque exemplaire d'un type de consommable.
   *
   * @param fablab les données du fablab
   * @param consommable le type de consommable
   * @return les quantités disponibles ou null si le type de
   *         consommable est inconnu
   */
  public static List<Integer> quantitesDisponibles(Fablab fablab,
      Consommable consommable) {
    List<Integer> stock = fablab.getQuantitesStock(consommable);
    if (stock == null) {
      return null;
    }
    int reste = fablab.quantiteReservee(consommable);
    List<Integer> resultat = new ArrayList<>();
    for (int quantite : stock) {
      int reserve = Math.min(reste, quantite);
      reste -= reserve;
      if (quantite - reserve > 0) {
        resultat.add(quantite - reserve);
      }
    }
    return resultat;
  }
}
