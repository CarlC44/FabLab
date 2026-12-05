package fablab;

/**
 * Categorie de l'etat actuel de la tache.
 */
public enum EtatTache {

  /**
   * La tache en cour de preparation.
   */
  PREPARATION,

  /**
   * La tache planifier.
   */

  PLANIFIEE,

  /**
   * La validation de la tache.
   */
  VALIDEE,

  /**
   * L'execution de la tache.
   */
  EXECUTEE,

  /**
   * Si la tache est abandonner.
   */
  ABANDONNE
}
