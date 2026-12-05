package fablab;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Definition de l'utilisateur.
 */
public class Utilisateur implements Serializable {

  /**
   * Identifiant de serialisation.
   */
  private static final long serialVersionUID = 1L;

  /**
   * Email de l'utilisateur.
   */
  private String email;

  /**
   * Mot de passe de l'utilisateur.
   */
  private String motDePasse;

  /**
   * Les informations de l'utilisateur (nom,prenom,etc).
   */
  private InformationPersonnelle informations;

  /**
   * Liste de message de l'utilisateur.
   */
  private List<Message> messages;

  /**
   * Creation d'un utilisateur.
   *
   * @param email de l'utilisateur
   * @param motDePasse de l'utilisateur
   * @param informations de l'utilisateur
   */
  public Utilisateur(String email, String motDePasse,
      InformationPersonnelle informations) {

    this.email = email;
    this.motDePasse = motDePasse;
    this.informations = informations;

    this.messages = new ArrayList<>();
  }

  /**
   * Avoir l'email de l'utilisateur.
   *
   * @return email de l'utilisateur
   */
  public String getEmail() {
    return email;
  }

  /**
   * Identifiant de connection.
   *
   * @param mdp de l'utilisateur
   * @return True si le mdp est correct et False sinon
   */
  public boolean verifierMotDePasse(String mdp) {
    return motDePasse.equals(mdp);
  }

  /**
   * Récupère les informations de l'utilisateur.
   *
   * @return les informations de l'utilisateur
   */
  public InformationPersonnelle getInformations() {
    return informations;
  }

  /**
   * Récupère la liste des messages de l'utilisateur.
   *
   * @return les messages de l'utilisateur
   */
  public List<Message> getMessages() {
    return messages;
  }


  @Override
  public boolean equals(Object obj) {

    if (!(obj instanceof Utilisateur)) {
      return false;
    }

    return Objects.equals(email, ((Utilisateur) obj).email);
  }

  @Override
  public int hashCode() {
    return Objects.hash(email);
  }
}
