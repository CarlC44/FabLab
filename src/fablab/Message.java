package fablab;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Représente un message échangé entre les utilisateurs et le gestionnaire.
 */
public class Message implements Serializable {

  /**
   * Identifiant de serialisation.
   */
  private static final long serialVersionUID = 1L;

  /**
   * Format d'affichage de la date d'un message.
   */
  private static final DateTimeFormatter FORMAT_DATE =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

  /**
   * L'expediteur du message.
   */
  private String expediteur;

  /**
   * Le destinataire du message.
   */
  private String destinataire;

  /**
   * Le contenu du message.
   */
  private String contenu;

  /**
   * La date d'envoie du message.
   */
  private LocalDateTime date;

  /**
   * Accusée de réception du message.
   */
  private boolean lu;

  /**
   * Ecriture d'un message.
   *
   * @param expediteur du message
   * @param destinataire du message
   * @param contenu du message
   */
  public Message(String expediteur, String destinataire, String contenu) {

    this.expediteur = expediteur;
    this.destinataire = destinataire;
    this.contenu = contenu;
    this.date = LocalDateTime.now();
    this.lu = false;
  }

  /**
   * Renvoi l'expediteur.
   *
   * @return l'expediteur du message
   */
  public String getExpediteur() {
    return expediteur;
  }

  /**
   * Renvoi du destinataire.
   *
   * @return le destinataire du message
   */
  public String getDestinataire() {
    return destinataire;
  }

  /**
   * Renvoi le contenu du message.
   *
   * @return le contenu du message
   */
  public String getContenu() {
    return contenu;
  }

  /**
   * Renvoi de la date.
   *
   * @return la date du message
   */
  public LocalDateTime getDate() {
    return date;
  }

  /**
   * Renvoi de l'accusée de réception du message.
   *
   * @return true si le message est lu
   */
  public boolean isLu() {
    return lu;
  }

  /**
   * Marque le message comme lu.
   */
  public void marquerCommeLu() {
    lu = true;
  }

  @Override
  public String toString() {
    return date.format(FORMAT_DATE) + " - " + expediteur + " : "
        + String.valueOf(contenu).replace('\n', ' ');
  }
}
