package fablab;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation de l'interface InterGestionnaire.
 */
public class Gestionnaire implements Serializable {

  /**
   * Identifiant de sérialisation (ne peut pas être modifié).
   */
  private static final long serialVersionUID = 1L;

  /**
   * Nom utilisé pour des messages du gestionnaire.
   */
  public static final String NOM = "Gestionnaire";

  /**
   * Liste de tous les messages liés au gestionnaire.
   */
  private List<Message> messages;

  /**
   * Constructeur permettant d'initialiser une liste de messages vide.
   */
  public Gestionnaire() {
    messages = new ArrayList<>();
  }

  /**
   * Ajoute un message dans la liste des messages.
   *
   * @param message le nouveau message ajouté à la liste
   */
  public void ajouterMessage(Message message) {
    messages.add(message);
  }

  /**
   * Retourne la liste de tous les messages associés aux gestionnaire.
   *
   * @return la liste messages
   */
  public List<Message> getMessages() {
    return messages;
  }

  /**
   * Récupère les messages non lus (ancien puis récent).
   *
   * @return les messages qui n'avaient pas encore été lus
   */
  public List<Message> recupererMessagesNonLus() {
    return OutilsMessages.recupererNonLus(messages);
  }

  /**
   * Récupère les messages déjà lus (ancien puis récent).
   *
   * @return les messages déjà lus
   */
  public List<Message> recupererMessagesLus() {
    return OutilsMessages.recupererLus(messages);
  }
}
