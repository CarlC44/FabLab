package fablab;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Classe outil de tri des messages entre le Gestionnaire et l'utilisateur.
 */
public final class OutilsMessages {

  /**
   * Classe utilitaire : ne peut pas être instanciée.
   */
  private OutilsMessages() {}

  /**
   * Récupère les messages non lus d'une liste (ancien puis récent).
   *
   * @param messages les messages où chercher
   * @return une nouvelle liste avec les messages qui étaient non lus qui le sont maintenant
   */
  public static List<Message> recupererNonLus(List<Message> messages) {
    List<Message> resultat = new ArrayList<>();
    for (Message message : messages) {
      if (!message.isLu()) {
        message.marquerCommeLu();
        resultat.add(message);
      }
    }
    resultat.sort(Comparator.comparing(Message::getDate));
    return resultat;
  }

  /**
   * Récupère les messages déjà lus d'une liste (ancien puis récent).
   *
   * @param messages les messages où chercher
   * @return une nouvelle liste avec les messages lus
   */
  public static List<Message> recupererLus(List<Message> messages) {
    List<Message> resultat = new ArrayList<>();
    for (Message message : messages) {
      if (message.isLu()) {
        resultat.add(message);
      }
    }
    resultat.sort(Comparator.comparing(Message::getDate));
    return resultat;
  }
}
