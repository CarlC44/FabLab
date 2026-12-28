package fablab;

/**
 * Exception levée quand il y a un problème avec le compte d'un utilisateur ou
 * sa connexion.
 *
 * @author Eric Cariou
 */
public class NonConnecteException extends Exception {

  /**
   * Identifiant de sérialisation.
   */
  private static final long serialVersionUID = -2876441299971092712L;

  // A COMPLETER SI BESOIN

  /**
   * Créer l'exception sans message.
   */
  public NonConnecteException() {
    super();
  }

  /**
   * Créer l'exception avec un message.
   *
   * @param message le message décrivant le problème
   */
  public NonConnecteException(String message) {
    super(message);
  }
}