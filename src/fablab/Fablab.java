package fablab;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Classe main du projet Fablab.
 */
public class Fablab implements Serializable {

  /**
   * Identifiant de sérialisation.
   */
  private static final long serialVersionUID = 1L;

  /**
   * Les équipements => clé : nom.
   */
  private Map<String, Equipement> equipements;

  /**
   * Les types de consommables => clé : nom.
   */
  private Map<String, Consommable> consommables;

  /**
   * Le stock avec les exemplaires disponibles => clé : pour chaque type de consommable.
   */
  private Map<Consommable, List<ExemplaireConsommable>> stock;

  /**
   * Les utilisateurs inscrits => clé : email.
   */
  private Map<String, Utilisateur> utilisateurs;

  /**
   * Les tâches de tous les utilisateurs => clé : identifiant.
   */
  private Map<Integer, Tache> taches;

  /**
   * Identifiant de la prochaine tâche créée.
   */
  private int prochainIdentifiantTache;

  /**
   * Le gestionnaire.
   */
  private Gestionnaire gestionnaire;

  /**
   * La date et l'heure actuelle.
   */
  private LocalDateTime dateCourante;

  /**
   * L'utilisateur connecté.
   */
  private Utilisateur utilisateurConnecte;

  /**
   * Crée un fablab vide.
   */
  public Fablab() {
    equipements = new LinkedHashMap<>();
    consommables = new LinkedHashMap<>();
    stock = new LinkedHashMap<>();
    utilisateurs = new LinkedHashMap<>();
    taches = new LinkedHashMap<>();
    prochainIdentifiantTache = 1;
    gestionnaire = new Gestionnaire();
    dateCourante = LocalDateTime.now();
    utilisateurConnecte = null;
  }

  /**
   * Ajoute un équipement.
   *
   * @param equipement l'équipement à ajouter
   * @return true si l'équipement a été ajouté, false sinon
   */
  public boolean ajouterEquipement(Equipement equipement) {
    if (equipement == null || equipements.containsKey(equipement.getNom())) {
      return false;
    }
    equipements.put(equipement.getNom(), equipement);
    return true;
  }

  /**
   * Renvoie un équipement à partir de son nom.
   *
   * @param nom le nom de l'équipement
   * @return l'équipement ou null s'il n'existe pas
   */
  public Equipement getEquipement(String nom) {
    return equipements.get(nom);
  }

  /**
   * Renvoie tous les équipements dans leur ordre de création.
   *
   * @return une copie de l'ensemble
   */
  public Set<Equipement> getEquipements() {
    return new LinkedHashSet<>(equipements.values());
  }

  /**
   * Ajoute un type de consommable initialisé à vide.
   *
   * @param consommable le type de consommable à ajouter
   * @return true si le type a été ajouté, false sinon
   */
  public boolean ajouterConsommable(Consommable consommable) {
    if (consommable == null || consommables.containsKey(consommable.getNom())) {
      return false;
    }
    consommables.put(consommable.getNom(), consommable);
    stock.put(consommable, new ArrayList<>());
    return true;
  }

  /**
   * Renvoie un type de consommable à partir de son nom.
   *
   * @param nom le nom du consommable
   * @return le consommable ou null s'il n'existe pas
   */
  public Consommable getConsommable(String nom) {
    return consommables.get(nom);
  }

  /**
   * Renvoie tous les types de consommables dans leur ordre de création.
   *
   * @return une copie de l'ensemble
   */
  public Set<Consommable> getConsommables() {
    return new LinkedHashSet<>(consommables.values());
  }

  /**
   * Indique si un type de consommable est connu.
   *
   * @param consommable le type de consommable
   * @return true si le type existe, false sinon
   */
  public boolean existeConsommable(Consommable consommable) {
    return consommable != null && stock.containsKey(consommable);
  }

  /**
   * Ajoute des nouveaux exemplaires d''un type de consommable du stock.
   *
   * @param consommable le type de consommable
   * @param nombre le nombre d'exemplaires à ajouter
   * @return true si les exemplaires ont été ajoutés, false sinon
   */
  public boolean ajouterExemplaires(Consommable consommable, int nombre) {
    if (!existeConsommable(consommable) || nombre <= 0) {
      return false;
    }
    List<ExemplaireConsommable> exemplaires = stock.get(consommable);
    for (int i = 0; i < nombre; i++) {
      exemplaires.add(new ExemplaireConsommable(consommable));
    }
    return true;
  }

  /**
   * Renvoie la quantité disponible de chaque exemplaire d'un type de consommable.
   *
   * @param consommable le type de consommable
   * @return les quantités des exemplaires ou null si le type est inconnu
   */
  public List<Integer> getQuantitesStock(Consommable consommable) {
    if (!existeConsommable(consommable)) {
      return null;
    }
    List<Integer> quantites = new ArrayList<>();
    for (ExemplaireConsommable exemplaire : stock.get(consommable)) {
      quantites.add(exemplaire.getQuantiteDisponible());
    }
    return quantites;
  }

  /**
   * Renvoie la quantité totale d'un type de consommable (réservations comprises).
   *
   * @param consommable le type de consommable
   * @return la quantité totale en stock
   */
  public int quantiteStock(Consommable consommable) {
    int total = 0;
    if (existeConsommable(consommable)) {
      for (ExemplaireConsommable exemplaire : stock.get(consommable)) {
        total += exemplaire.getQuantiteDisponible();
      }
    }
    return total;
  }

  /**
   * Renvoie la quantité d'un type de consommable réservée.
   *
   * @param consommable le type de consommable
   * @return la quantité réservée
   */
  public int quantiteReservee(Consommable consommable) {
    int total = 0;
    for (Tache tache : taches.values()) {
      if (!tache.estExecutee()) {
        total += tache.getConsommablesReserves().getOrDefault(consommable, 0);
      }
    }
    return total;
  }

  /**
   * Renvoie la quantité qui peut encore être réservée.
   *
   * @param consommable le type de consommable
   * @return la quantité encore réservable
   */
  public int quantiteDisponible(Consommable consommable) {
    return quantiteStock(consommable) - quantiteReservee(consommable);
  }

  /**
   * Retire définitivement une quantité du stock.
   *
   * @param consommable le type de consommable
   * @param quantite la quantité à consommer
   * @return true si la quantité a été retirée, false sinon
   */
  public boolean consommerStock(Consommable consommable, int quantite) {
    if (quantite <= 0 || quantite > quantiteStock(consommable)) {
      return false;
    }
    int reste = quantite;
    Iterator<ExemplaireConsommable> iterateur = stock.get(consommable).iterator();
    while (reste > 0 && iterateur.hasNext()) {
      ExemplaireConsommable exemplaire = iterateur.next();
      int prelevement = Math.min(reste, exemplaire.getQuantiteDisponible());
      exemplaire.retirerQuantite(prelevement);
      reste -= prelevement;
      if (exemplaire.estVide()) {
        iterateur.remove();
      }
    }
    return true;
  }

  /**
   * Ajoute un utilisateur.
   *
   * @param utilisateur l'utilisateur à ajouter
   * @return true si l'utilisateur a été ajouté, false s'il existe déjà
   */
  public boolean ajouterUtilisateur(Utilisateur utilisateur) {
    if (utilisateur == null
        || utilisateurs.containsKey(utilisateur.getEmail())) {
      return false;
    }
    utilisateurs.put(utilisateur.getEmail(), utilisateur);
    return true;
  }

  /**
   * Renvoie un utilisateur.
   *
   * @param email l'email de l'utilisateur
   * @return l'utilisateur ou null s'il n'existe pas
   */
  public Utilisateur getUtilisateur(String email) {
    return utilisateurs.get(email);
  }

  /**
   * Renvoie tous les utilisateurs, dans leur ordre d'inscription.
   *
   * @return une copie de l'ensemble
   */
  public Set<Utilisateur> getUtilisateurs() {
    return new LinkedHashSet<>(utilisateurs.values());
  }

  /**
   * Attribue un nouvel identifiant unique de tâche.
   *
   * @return le prochaine ID de tâche
   */
  public int creerIdentifiantTache() {
    return prochainIdentifiantTache++;
  }

  /**
   * Ajoute une tâche.
   *
   * @param tache la tâche à ajouter
   * @return si la tâche a été ajoutée et n'existe pas déjà, false sinon
   */
  public boolean ajouterTache(Tache tache) {
    if (tache == null || taches.containsKey(tache.getIdentifiant())) {
      return false;
    }
    taches.put(tache.getIdentifiant(), tache);
    return true;
  }

  /**
   * Renvoie une tâche.
   *
   * @param identifiant l'identifiant de la tâche
   * @return la tâche ou null si elle n'existe pas
   */
  public Tache getTache(int identifiant) {
    return taches.get(identifiant);
  }

  /**
   * Supprime définitivement une tâche.
   *
   * @param identifiant l'identifiant de la tâche
   * @return true si la tâche existait et a été supprimée
   */
  public boolean supprimerTache(int identifiant) {
    return taches.remove(identifiant) != null;
  }

  /**
   * Renvoie toutes les tâches des utilisateurs, dans l'ordre de création.
   *
   * @return une copie de l'ensemble
   */
  public Set<Tache> getTaches() {
    return new LinkedHashSet<>(taches.values());
  }

  /**
   * Renvoie le gestionnaire.
   *
   * @return le gestionnaire
   */
  public Gestionnaire getGestionnaire() {
    return gestionnaire;
  }

  /**
   * Renvoie la date et l'heure courantes.
   *
   * @return la date et l'heure courantes
   */
  public LocalDateTime getDateCourante() {
    return dateCourante;
  }

  /**
   * Modifie la date et l'heure courantes.
   *
   * @param dateCourante la nouvelle date et heure courantes
   */
  public void setDateCourante(LocalDateTime dateCourante) {
    if (dateCourante != null) {
      this.dateCourante = dateCourante;
    }
  }

  /**
   * Renvoie l'utilisateur connecté.
   *
   * @return l'utilisateur connecté ou null
   */
  public Utilisateur getUtilisateurConnecte() {
    return utilisateurConnecte;
  }

  /**
   * Définit l'utilisateur connecté.
   *
   * @param utilisateurConnecte l'utilisateur connecté ou null pour déconnecter
   */
  public void setUtilisateurConnecte(Utilisateur utilisateurConnecte) {
    this.utilisateurConnecte = utilisateurConnecte;
  }

  /**
   * Remplace tout le contenu de ce fablab par celui d'un autre fablab.
   *
   * @param autre le fablab dont on reprend le contenu
   */
  public void remplacerPar(Fablab autre) {
    if (autre == null || autre == this) {
      return;
    }
    equipements = autre.equipements;
    consommables = autre.consommables;
    stock = autre.stock;
    utilisateurs = autre.utilisateurs;
    taches = autre.taches;
    prochainIdentifiantTache = autre.prochainIdentifiantTache;
    gestionnaire = autre.gestionnaire;
    dateCourante = autre.dateCourante;
    utilisateurConnecte = autre.utilisateurConnecte;
  }
}
