package fablab;

import io.InterSauvegarde;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/**
 * État et logique métier du fablab.
 * <p>
 * Cette classe contient toutes les données de l'application (utilisateurs,
 * équipements, consommables, stock, tâches, messages) et l'implémentation de
 * tous les services. Elle n'implémente pas directement les interfaces
 * {@link InterUtilisateur} et {@link InterGestionnaire} car celles-ci déclarent
 * toutes les deux des méthodes de même signature pour les messages
 * ({@code recupererMessagesNonLus} et {@code recupererMessagesLus}) avec des
 * sens différents selon l'appelant. Deux classes façades,
 * {@link ServiceUtilisateur} et {@link ServiceGestionnaire}, partagent donc la
 * même instance de cette classe et délèguent chaque service à la méthode
 * correspondante : les deux fenêtres de l'interface graphique voient ainsi les
 * mêmes données.
 * <p>
 * Choix de conception importants :
 * <ul>
 * <li>les équipements et les consommables sont identifiés par leur nom unique,
 * les utilisateurs par leur email et les tâches par un numéro unique attribué à
 * la création ;</li>
 * <li>quand une quantité de consommable est réservée pour une tâche, elle est
 * immédiatement retirée du stock disponible (l'inventaire ne montre donc que ce
 * qui reste réellement disponible). Si la tâche est annulée, les quantités
 * réservées sont remises dans les exemplaires d'origine ; si elle est exécutée,
 * elles sont définitivement consommées ;</li>
 * <li>la date et l'heure « courantes » peuvent être forcées par le gestionnaire
 * ({@link #changerDateHeure(LocalDateTime)}), ce qui permet de tester la
 * planification et l'exécution des tâches sans attendre l'heure réelle.</li>
 * </ul>
 */
public class Fablab implements InterSauvegarde, Serializable {

  /**
   * Utilisateurs inscrits, indexés par email.
   */
  private Map<String, Utilisateur> utilisateurs;

  /**
   * Équipements du fablab, indexés par nom.
   */
  private Map<String, Equipement> equipements;

  /**
   * Types de consommables du fablab, indexés par nom.
   */
  private Map<String, Consommable> consommables;

  /**
   * Stock : exemplaires disponibles pour chaque type de consommable.
   */
  private Map<Consommable, List<ExemplaireConsommable>> stock;

  /**
   * Toutes les tâches créées, indexées par identifiant.
   */
  private Map<Integer, Tache> taches;

  /**
   * Détail des réservations de stock de chaque tâche, pour pouvoir remettre les
   * quantités dans les bons exemplaires en cas d'annulation.
   */
  // private Map<Integer, List<Reservation>> reservations;

  /**
   * Le gestionnaire (principalement sa boîte de messages).
   */
  private Gestionnaire gestionnaire;

  /**
   * Email de l'utilisateur actuellement connecté, ou {@code null}.
   */
  private String emailConnecte;

  /**
   * Prochain identifiant de tâche à attribuer.
   */
  private int prochainIdentifiantTache;

  /**
   * Date et heure courantes forcées par le gestionnaire, ou {@code null} pour
   * utiliser la date et l'heure réelles.
   */
  private LocalDateTime dateHeure;

  /**
   * Crée un fablab vide : aucun utilisateur, aucun équipement, aucun
   * consommable, aucune tâche.
   */
  public Fablab() {
    utilisateurs = new HashMap<>();
    equipements = new HashMap<>();
    consommables = new HashMap<>();
    stock = new HashMap<>();
    taches = new HashMap<>();
    // reservations = new HashMap<>();
    gestionnaire = new Gestionnaire();
    emailConnecte = null;
    prochainIdentifiantTache = 1;
    dateHeure = null;
  }

  /**
   * Renvoie la date et l'heure considérées comme courantes.
   *
   * @return la date forcée par le gestionnaire si elle existe, sinon la date et
   *         l'heure réelles
   */
  public LocalDateTime dateHeureCourante() {
    return dateHeure!= null ? dateHeure : LocalDateTime.now();
  }

  @Override
  public void sauvegarderDonnees(String nomFichier) throws IOException {
    try (ObjectOutputStream sortie =
        new ObjectOutputStream(new FileOutputStream(nomFichier))) {
      sortie.writeObject(this);
    }

  }

  @Override
  public void chargerDonnees(String nomFichier) throws IOException {
    // TODO Auto-generated method stub

  }

}
