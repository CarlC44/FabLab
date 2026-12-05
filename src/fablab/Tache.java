package fablab;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Représente une tâche d'un utilisateur.
 *
 * @author Yohann Guyot
 */
public class Tache implements Serializable {

  /**
   * Identifiant de sérialisation.
   */
  private static final long serialVersionUID = 1L;

  /**
   * Numéro unique de la tâche (ne peut pas être modifié).
   */
  private int identifiant;

  /**
   * Email du créateur de la tâche (ne peut pas être modifié).
   */
  private String emailCreateur;

  /**
   * Equipement utilisé (ne peut pas être modifié).
   */
  private Equipement equipement;

  /**
   * Description textuelle (ne peut pas être modifié).
   */
  private String description;

  /**
   * Chemin de l'image associée.
   */
  private String image;

  /**
   * Etat de la tâche.
   */
  private EtatTache etat;

  /**
   * Date et heure de début.
   */
  private LocalDateTime debut;

  /**
   * Durée totale en minutes.
   */
  private int duree;

  /**
   * Indique si la tâche est payée.
   */
  private boolean payee;

  /**
   * Montant payé.
   */
  private double prixPaye;

  /**
   * Consommables attendus.
   */
  private Map<Consommable, Integer> consommablesAttendus;

  /**
   * Consommables déjà réservés.
   */
  private Map<Consommable, Integer> consommablesReserves;

  /**
   * Constructeur d'une tâche.
   *
   * @param identifiant l'identifiant de la tâche
   * @param emailCreateur email du créateur de la tâche
   * @param equipement équipement utilisé pour la tâche
   * @param description description de la tâche
   */

  public Tache(int identifiant, String emailCreateur, Equipement equipement,
      String description) {
    this.identifiant = identifiant;
    this.emailCreateur = emailCreateur;
    this.equipement = equipement;
    this.description = description;
    this.image = null;
    this.etat = EtatTache.PREPARATION;
    this.payee = false;
    this.prixPaye = 0.0;
    consommablesAttendus = new HashMap<>();
    consommablesReserves = new HashMap<>();
  }

  /**
   * Renvoie l'identifiant de la tâche.
   *
   * @return l'identifiant de la tâche
   */
  public int getIdentifiant() {
    return identifiant;
  }

  /**
   * Renvoie l'email de la tâche.
   *
   * @return l'email de la tâche
   */
  public String getEmailCreateur() {
    return emailCreateur;
  }

  /**
   * Renvoie l'équipement de la tâche.
   *
   * @return l'équipement de la tâche
   */
  public Equipement getEquipement() {
    return equipement;
  }

  /**
   * Renvoie la description de la tâche.
   *
   * @return la description de la tâche
   */
  public String getDescription() {
    return description;
  }

  /**
   * Renvoie l'image de la tâche.
   *
   * @return l'image de la tâche
   */
  public String getImage() {
    return image;
  }

  /**
   * Renvoie l'état de la tâche.
   *
   * @return l'état de la tâche
   */
  public EtatTache getEtat() {
    return etat;
  }

  /**
   * Renvoie la date de la tâche.
   *
   * @return la date de la tâche
   */
  public LocalDateTime getDebut() {
    return debut;
  }

  /**
   * Renvoie la durée de la tâche.
   *
   * @return la durée de la tâche
   */
  public int getDuree() {
    return duree;
  }

  /**
   * Indique si la tâche a été payée.
   *
   * @return true si la tâche a été payée
   */
  public boolean isPayee() {
    return payee;
  }

  /**
   * Renvoie le prix de la tâche.
   *
   * @return le prix de la tâche
   */
  public double getPrixPaye() {
    return prixPaye;
  }

  /**
   * Modifie le chemin d'accès à l'image.
   *
   * @param image le chemin d'accès à l'image
   */
  public void setImage(String image) {
    this.image = image;
  }

  /**
   * Ajout d'un consommable attendu.
   *
   * @param consommable nouveau consommable
   * @param quantite quantité du nouveau consommable
   */
  public void ajouterConsommableAttendu(Consommable consommable, int quantite) {
    consommablesAttendus.merge(consommable, quantite, Integer::sum);
  }

  /**
   * Ajout d'une réservation.
   *
   * @param consommable consommable réservé
   * @param quantite quantité réservée
   */
  public void ajouterConsommableReserve(Consommable consommable, int quantite) {
    consommablesReserves.merge(consommable, quantite, Integer::sum);
  }

  /**
   * Retire une quantité réservée.
   *
   * @param consommable consommable à retirer de la réservation
   * @param quantite quantité à retirer de la réservation
   */
  public void retirerConsommableReserve(Consommable consommable, int quantite) {
    Integer actuelle = consommablesReserves.get(consommable);
    if (actuelle == null) {
      return;
    }
    int restante = actuelle - quantite;
    if (restante <= 0) {
      consommablesReserves.remove(consommable);
    } else {
      consommablesReserves.put(consommable, restante);
    }
  }

  /**
   * Retourne les consommables attendus.
   *
   * @return une copie de la map des consommables attendus
   */
  public Map<Consommable, Integer> getConsommablesAttendus() {
    return new HashMap<>(consommablesAttendus);
  }

  /**
   * Retourne les consommables réservés.
   *
   * @return une copie de la map des consommables réservés
   */
  public Map<Consommable, Integer> getConsommablesReserves() {
    return new HashMap<>(consommablesReserves);
  }

  /**
   * Indique si tous les consommables sont réservés.
   *
   * @return true si complet
   */
  public boolean tousConsommablesReserves() {

    for (Map.Entry<Consommable, Integer> entree : consommablesAttendus
        .entrySet()) {

      int attendu = entree.getValue();
      int reserve = consommablesReserves.getOrDefault(entree.getKey(), 0);
      if (reserve < attendu) {
        return false;
      }
    }
    return true;
  }

  /**
   * Planifie la tâche.
   *
   * @param debut date de début de la tâche
   * @param duree durée prévue de la tâche
   */
  public void planifier(LocalDateTime debut, int duree) {
    this.debut = debut;
    this.duree = duree;
    etat = EtatTache.PLANIFIEE;
  }

  /**
   * Validation et paiement.
   *
   * @param prix le prix a payé
   */
  public void valider(double prix) {
    payee = true;
    prixPaye = prix;
    etat = EtatTache.VALIDEE;
  }

  /**
   * Marque la tâche comme exécutée.
   */
  public void executer() {
    etat = EtatTache.EXECUTEE;
  }

  /**
   * Indique si la tâche est exécutée.
   *
   * @return true si exécutée
   */
  public boolean estExecutee() {
    return etat == EtatTache.EXECUTEE;
  }

  /**
   * Indique si la tâche est validée.
   *
   * @return true si validée
   */
  public boolean estValidee() {
    return etat == EtatTache.VALIDEE;
  }

  /**
   * Indique si la tâche est planifiée.
   *
   * @return true si planifiée
   */
  public boolean estPlanifiee() {
    return etat == EtatTache.PLANIFIEE;
  }

  /**
   * Indique si la tâche est encore en préparation.
   *
   * @return true si préparation
   */
  public boolean estEnPreparation() {
    return etat == EtatTache.PREPARATION;
  }

  @Override
  public int hashCode() {
    return Objects.hash(identifiant);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    Tache autre = (Tache) obj;
    return identifiant == autre.identifiant;
  }

  @Override
  public String toString() {
    return "Tache #" + identifiant + " (" + etat + ")";
  }
}
