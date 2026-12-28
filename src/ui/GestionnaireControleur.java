package ui;

import fablab.CategorieEquipement;
import fablab.Consommable;
import fablab.Equipement;
import fablab.Fablab;
import fablab.InterGestionnaire;
import fablab.Message;
import fablab.Tache;
import fablab.Utilisateur;
import io.InterSauvegarde;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Window;

/**
 * Classe du contrôleur JavaFX pour la fenêtre gestionnaire. Il n'est pas utile
 * de commenter les attributs liés à l'interface ni les méthodes d'action.
 */
public class GestionnaireControleur {

  @FXML
  private ResourceBundle resources;

  @FXML
  private URL location;

  @FXML
  private CheckBox checkboxExecuteesTache;

  @FXML
  private CheckBox checkboxPlanifieesTache;

  @FXML
  private CheckBox checkboxPreparationTache;

  @FXML
  private CheckBox checkboxSecableConsommable;

  @FXML
  private CheckBox checkboxValideesTache;

  @FXML
  private ChoiceBox<CategorieEquipement> choiceboxCategorieEquipement;

  @FXML
  private TextField entreEmailUtilisateurMessage;

  @FXML
  private TextField entreEmailUtilisateurTache;

  @FXML
  private TextField entreeDateHeureTache;

  @FXML
  private DatePicker entreeDebutPeriodeTache;

  @FXML
  private TextField entreeDureeTache;

  @FXML
  private DatePicker entreeFinPeriodeTache;

  @FXML
  private TextField entreeIdentifiantTache;

  @FXML
  private TextField entreeNomConsommable;

  @FXML
  private TextField entreeNomEquipement;

  @FXML
  private TextField entreeNomUtilisateurMessage;

  @FXML
  private TextField entreeNombreExemplairesCommande;

  @FXML
  private TextField entreeNombreTachesExecuteesEquipement;

  @FXML
  private DatePicker entreeNouvelleDateCourante;

  @FXML
  private TextField entreeNouvelleHeureCourante;

  @FXML
  private TextField entreeNouvelleMinuteCourante;

  @FXML
  private TextField entreePrenomUtilisateurMessage;

  @FXML
  private TextField entreePrixHoraireEquipement;

  @FXML
  private TextField entreePrixUnitaireConsommable;

  @FXML
  private TextField entreeQuantiteInitialeConsommable;

  @FXML
  private TextField entreeStockConsommable;

  @FXML
  private TextField entreeTauxOccupationMoyenEquipement;

  @FXML
  private TextField entreeUniteConsommable;

  @FXML
  private Label labelListeConsommables;

  @FXML
  private Label labelListeEquipements;

  @FXML
  private Label labelListeTaches;

  @FXML
  private ListView<Consommable> listeConsommables;

  @FXML
  private ListView<Equipement> listeEquipements;

  @FXML
  private ListView<Message> listeMessages;

  @FXML
  private ListView<Tache> listeTaches;

  @FXML
  private StackPane panePhotoEquipement;

  @FXML
  private TextArea zoneTexteDescriptionConsommable;

  @FXML
  private TextArea zoneTexteDescriptionEquipement;

  @FXML
  private TextArea zoneTexteDescriptionTache;

  @FXML
  private TextArea zoneTexteMessage;

  /**
   * Format d'affichage de la date et de l'heure d'une tâche.
   */
  private static final DateTimeFormatter FORMAT_DATE_HEURE =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

  /**
   * Format d'affichage d'un jour dans les libellés des listes.
   */
  private static final DateTimeFormatter FORMAT_JOUR =
      DateTimeFormatter.ofPattern("dd/MM/yyyy");

  /**
   * Les services du gestionnaire.
   */
  private InterGestionnaire service;

  /**
   * Le service de sauvegarde et de chargement.
   */
  private InterSauvegarde sauvegarde;

  /**
   * Les données du fablab.
   */
  private Fablab fablab;

  /**
   * La synchronisation avec le calendrier.
   */
  private SynchroCalendrier synchro;

  /**
   * Donne au contrôleur les services qu'il utilise.
   *
   * @param service les services du gestionnaire
   * @param sauvegarde le service de sauvegarde et de chargement
   * @param fablab les données du fablab (lecture seule)
   * @param synchro la synchronisation avec le calendrier
   */
  public void setServices(InterGestionnaire service,
      InterSauvegarde sauvegarde, Fablab fablab, SynchroCalendrier synchro) {
    this.service = service;
    this.sauvegarde = sauvegarde;
    this.fablab = fablab;
    this.synchro = synchro;
  }

  /**
   * Renvoie la fenêtre du gestionnaire.
   *
   * @return la fenêtre
   */
  private Window fenetre() {
    return listeEquipements.getScene().getWindow();
  }

  /**
   * Remplit la liste des équipements et son libellé.
   *
   * @param equipements les équipements à afficher
   * @param libelle ce que contient la liste
   */
  private void afficherEquipements(Collection<Equipement> equipements,
      String libelle) {
    listeEquipements.getItems().setAll(equipements);
    labelListeEquipements.setText(libelle);
  }

  /**
   * Remplit la liste des consommables et son libellé.
   *
   * @param consommables les consommables à afficher
   * @param libelle ce que contient la liste
   */
  private void afficherConsommables(Collection<Consommable> consommables,
      String libelle) {
    listeConsommables.getItems().setAll(consommables);
    labelListeConsommables.setText(libelle);
  }

  /**
   * Remplit la liste des tâches et son libellé.
   *
   * @param taches les tâches à afficher
   * @param libelle ce que contient la liste
   */
  private void afficherTaches(Collection<Tache> taches, String libelle) {
    listeTaches.getItems().setAll(taches);
    labelListeTaches.setText(libelle);
  }

  /**
   * Remplit les champs d'un équipement et affiche sa photo.
   *
   * @param equipement l'équipement à afficher
   */
  private void remplirEquipement(Equipement equipement) {
    entreeNomEquipement.setText(equipement.getNom());
    zoneTexteDescriptionEquipement.setText(equipement.getDescription());
    entreePrixHoraireEquipement
        .setText(String.valueOf(equipement.getPrixHoraire()));
    choiceboxCategorieEquipement.setValue(equipement.getCategorie());
    OutilsInterface.afficherImage(panePhotoEquipement, equipement.getPhoto());
  }

  /**
   * Remplit les champs d'un consommable.
   *
   * @param consommable le consommable à afficher
   */
  private void remplirConsommable(Consommable consommable) {
    entreeNomConsommable.setText(consommable.getNom());
    zoneTexteDescriptionConsommable.setText(consommable.getDescription());
    entreeQuantiteInitialeConsommable
        .setText(String.valueOf(consommable.getQuantiteInitiale()));
    entreeUniteConsommable.setText(consommable.getUnite());
    entreePrixUnitaireConsommable
        .setText(String.valueOf(consommable.getPrixExemplaire()));
    checkboxSecableConsommable.setSelected(consommable.isSecable());
    List<Integer> quantites = service.quantitesConsommable(consommable);
    if (quantites == null) {
      entreeStockConsommable.setText("");
    } else {
      entreeStockConsommable.setText(quantites.stream().map(String::valueOf)
          .collect(Collectors.joining(";")));
    }
  }

  /**
   * Renvoie l'équipement sélectionné.
   *
   * @return l'équipement sélectionné ou null
   */
  private Equipement equipementSelectionne() {
    Equipement equipement =
        listeEquipements.getSelectionModel().getSelectedItem();
    if (equipement == null) {
      OutilsInterface
          .afficherErreur("Sélectionnez d'abord un équipement dans la liste.");
    }
    return equipement;
  }

  /**
   * Renvoie le consommable sélectionné.
   *
   * @return le consommable sélectionné ou null
   */
  private Consommable consommableSelectionne() {
    Consommable consommable =
        listeConsommables.getSelectionModel().getSelectedItem();
    if (consommable == null) {
      OutilsInterface.afficherErreur(
          "Sélectionnez d'abord un consommable dans la liste.");
    }
    return consommable;
  }

  /**
   * Renvoie la tâche sélectionnée.
   *
   * @return la tâche sélectionnée ou null
   */
  private Tache tacheSelectionnee() {
    Tache tache = listeTaches.getSelectionModel().getSelectedItem();
    if (tache == null) {
      OutilsInterface
          .afficherErreur("Sélectionnez d'abord une tâche dans la liste.");
    }
    return tache;
  }

  /**
   * Indique si un clic de souris a eu lieu dans une liste.
   *
   * @param event le clic
   * @param liste la liste à tester
   * @return true si le clic vient de cette liste
   */
  private static boolean clicDansListe(MouseEvent event, ListView<?> liste) {
    Object cible = event.getTarget();
    while (cible instanceof Node noeud) {
      if (noeud == liste) {
        return true;
      }
      cible = noeud.getParent();
    }
    return false;
  }

  /**
   * Décrit la portée d'un affichage de tâches pour le libellé de la liste.
   *
   * @param email l'email saisi
   * @param debut le premier jour de la période ou null
   * @param fin le dernier jour de la période ou null
   * @param avecFiltres true si les cases à cocher sont appliquées
   * @return le texte décrivant les tâches affichées
   */
  private String libelleTaches(String email, LocalDate debut, LocalDate fin,
      boolean avecFiltres) {
    StringBuilder texte = new StringBuilder("Tâches de ");
    texte.append(email.isEmpty() ? "tous les utilisateurs" : email);
    if (debut != null && fin != null) {
      texte.append(" du ").append(debut.format(FORMAT_JOUR)).append(" au ")
          .append(fin.format(FORMAT_JOUR));
    }
    List<String> filtres = new ArrayList<>();
    if (!avecFiltres) {
      return texte.toString();
    }
    if (checkboxPreparationTache.isSelected()) {
      filtres.add("en préparation");
    }
    if (checkboxPlanifieesTache.isSelected()) {
      filtres.add("planifiées");
    }
    if (checkboxValideesTache.isSelected()) {
      filtres.add("validées");
    }
    if (checkboxExecuteesTache.isSelected()) {
      filtres.add("exécutées");
    }
    return texte.toString() + (filtres.isEmpty() ? ""
        : " (" + String.join(", ", filtres) + ")");
  }

  /**
   * Affiche les tâches d'un utilisateur ou de tous sur la période saisie.
   *
   * @param avecFiltres true pour appliquer les cases à cocher
   */
  private void afficherTachesFiltrees(boolean avecFiltres) {
    String email = entreEmailUtilisateurTache.getText().trim();
    LocalDate jourDebut = entreeDebutPeriodeTache.getValue();
    LocalDate jourFin = entreeFinPeriodeTache.getValue();
    if ((jourDebut == null) != (jourFin == null)) {
      OutilsInterface.afficherErreur(
          "Renseignez les deux dates de la période, ou aucune des deux.");
      return;
    }
    LocalDateTime debut = OutilsInterface.debutJournee(jourDebut);
    LocalDateTime fin = OutilsInterface.finJournee(jourFin);
    boolean preparation = avecFiltres && checkboxPreparationTache.isSelected();
    boolean planifiees = avecFiltres && checkboxPlanifieesTache.isSelected();
    boolean validees = avecFiltres && checkboxValideesTache.isSelected();
    boolean executees = avecFiltres && checkboxExecuteesTache.isSelected();
    Set<Tache> taches;
    if (!avecFiltres) {
      taches = debut == null ? service.recupererToutesTaches(email)
          : service.recupererToutesTachesPeriode(email, debut, fin);
    } else if (debut == null) {
      taches = service.recupererFiltresTache(email, preparation, planifiees,
          validees, executees);
    } else {
      taches = service.recupererFiltresTachePeriode(email, preparation,
          planifiees, validees, executees, debut, fin);
    }
    if (taches == null) {
      OutilsInterface.afficherErreur("Aucun affichage possible : utilisateur "
          + "inconnu, période invalide (la fin précède le début) ou filtres "
          + "contradictoires (« en préparation » exclut les autres).");
      return;
    }
    afficherTaches(taches,
        libelleTaches(email, jourDebut, jourFin, avecFiltres));
  }

  /**
   * Ajoute la photo d'un équipement à partir d'un chemin de fichier.
   *
   * @param equipement l'équipement concerné
   * @param chemin le chemin du fichier image
   */
  private void ajouterPhoto(Equipement equipement, String chemin) {
    if (service.ajouterPhotoEquipement(equipement, chemin)) {
      OutilsInterface.afficherImage(panePhotoEquipement,
          equipement.getPhoto());
    } else {
      OutilsInterface.afficherErreur(
          "Le fichier n'existe pas ou n'est pas une image lisible.");
    }
  }

  /**
   * Remet à zéro l'affichage de la fenêtre.
   */
  private void reinitialiserAffichage() {
    listeMessages.getItems().clear();
    listeEquipements.getItems().clear();
    listeConsommables.getItems().clear();
    listeTaches.getItems().clear();
    labelListeEquipements.setText("...");
    labelListeConsommables.setText("...");
    labelListeTaches.setText("...");
    panePhotoEquipement.getChildren().clear();
    for (TextField champ : new TextField[] {entreEmailUtilisateurMessage,
        entreeNomUtilisateurMessage, entreePrenomUtilisateurMessage,
        entreeNomEquipement, entreePrixHoraireEquipement,
        entreeNomConsommable, entreeQuantiteInitialeConsommable,
        entreeUniteConsommable, entreePrixUnitaireConsommable,
        entreeStockConsommable, entreeNombreExemplairesCommande,
        entreeDateHeureTache, entreeDureeTache, entreeIdentifiantTache,
        entreEmailUtilisateurTache, entreeTauxOccupationMoyenEquipement,
        entreeNombreTachesExecuteesEquipement}) {
      champ.setText("");
    }
    zoneTexteMessage.setText("");
    zoneTexteDescriptionEquipement.setText("");
    zoneTexteDescriptionConsommable.setText("");
    zoneTexteDescriptionTache.setText("");
    checkboxSecableConsommable.setSelected(false);
  }

  @FXML
  void actionBoutonAfficherConsommablesUtilisablesEquipement(
      ActionEvent event) {
    Equipement equipement = equipementSelectionne();
    if (equipement == null) {
      return;
    }
    Set<Consommable> consommables =
        service.recupererConsommablesEquipement(equipement);
    if (consommables == null) {
      OutilsInterface.afficherErreur("Équipement inconnu.");
      return;
    }
    afficherConsommables(consommables,
        "Consommables utilisables pour " + equipement.getNom());
  }

  @FXML
  void actionBoutonAfficherEquipementNom(ActionEvent event) {
    String nom = entreeNomEquipement.getText().trim();
    Equipement equipement = service.equipementNom(nom);
    if (equipement == null) {
      afficherEquipements(List.of(), "Aucun équipement nommé « " + nom + " »");
    } else {
      afficherEquipements(List.of(equipement),
          "L'équipement nommé « " + nom + " »");
    }
  }

  @FXML
  void actionBoutonAfficherEquipementsCategorie(ActionEvent event) {
    CategorieEquipement categorie = choiceboxCategorieEquipement.getValue();
    if (categorie == null) {
      OutilsInterface.afficherErreur("Choisissez d'abord une catégorie.");
      return;
    }
    afficherEquipements(service.equipementsCategorie(categorie),
        "Équipements de catégorie " + categorie);
  }

  @FXML
  void actionBoutonAfficherStatisitiques(ActionEvent event) {
    Equipement equipement = equipementSelectionne();
    if (equipement == null) {
      return;
    }
    LocalDate debut = entreeDebutPeriodeTache.getValue();
    LocalDate fin = entreeFinPeriodeTache.getValue();
    if (debut == null || fin == null) {
      OutilsInterface.afficherErreur(
          "Renseignez le début et la fin de la période.");
      return;
    }
    int taux = service.tauxOccupationMoyen(equipement, debut, fin);
    int nombre = service.nombreTachesExecutees(equipement, debut, fin);
    if (taux < 0 || nombre < 0) {
      OutilsInterface.afficherErreur(
          "Période invalide : la fin précède le début.");
      return;
    }
    entreeTauxOccupationMoyenEquipement.setText(taux + " %");
    entreeNombreTachesExecuteesEquipement.setText(String.valueOf(nombre));
  }

  @FXML
  void actionBoutonAfficherTachesJour(ActionEvent event) {
    afficherTaches(service.recupererTachesAujourdhui(),
        "Tâches de la journée courante");
  }

  @FXML
  void actionBoutonAfficherTachesPeriode(ActionEvent event) {
    afficherTachesFiltrees(false);
  }

  @FXML
  void actionBoutonAfficherTachesPeriodeFiltres(ActionEvent event) {
    afficherTachesFiltrees(true);
  }

  @FXML
  void actionBoutonAfficherTousConsommables(ActionEvent event) {
    afficherConsommables(service.recupererTousConsommables(),
        "Tous les consommables");
  }

  @FXML
  void actionBoutonAfficherTousEquipements(ActionEvent event) {
    afficherEquipements(service.tousLesEquipements(), "Tous les équipements");
  }

  @FXML
  void actionBoutonAfficherToutesTaches(ActionEvent event) {
    afficherTaches(service.recupererToutesTaches(null),
        "Toutes les tâches");
  }

  @FXML
  void actionBoutonAjouterConsommableEquipement(ActionEvent event) {
    Equipement equipement = equipementSelectionne();
    Consommable consommable = consommableSelectionne();
    if (equipement == null || consommable == null) {
      return;
    }
    if (service.ajouterConsommableAutorise(equipement, consommable)) {
      OutilsInterface.afficherInformation(consommable.getNom()
          + " est maintenant utilisable pour " + equipement.getNom() + ".");
    } else {
      OutilsInterface.afficherErreur("Ajout impossible.");
    }
  }

  @FXML
  void actionBoutonChangerDateHeureCourante(ActionEvent event) {
    LocalDate jour = entreeNouvelleDateCourante.getValue();
    Integer heure =
        OutilsInterface.parserEntier(entreeNouvelleHeureCourante.getText());
    Integer minute =
        OutilsInterface.parserEntier(entreeNouvelleMinuteCourante.getText());
    if (jour == null || heure == null || minute == null || heure < 0
        || heure > 23 || minute < 0 || minute > 59) {
      OutilsInterface.afficherErreur("Choisissez une date et saisissez une "
          + "heure (0 à 23) et des minutes (0 à 59).");
      return;
    }
    LocalDateTime nouvelle = jour.atTime(heure, minute);
    if (service.changerDateHeure(nouvelle)) {
      synchro.changerDateHeure(nouvelle);
      OutilsInterface.afficherInformation("La date et l'heure courantes sont "
          + "maintenant le " + nouvelle.format(FORMAT_DATE_HEURE) + ".");
    }
  }

  @FXML
  void actionBoutonCommanderExemplairesConsommable(ActionEvent event) {
    Consommable consommable = consommableSelectionne();
    if (consommable == null) {
      return;
    }
    Integer nombre = OutilsInterface
        .parserEntier(entreeNombreExemplairesCommande.getText());
    if (nombre == null || !service.commanderExemplairesConsommable(consommable,
        nombre)) {
      OutilsInterface.afficherErreur("Le nombre d'exemplaires doit être un "
          + "entier strictement positif.");
      return;
    }
    remplirConsommable(consommable);
    OutilsInterface.afficherInformation(nombre + " exemplaire(s) de "
        + consommable.getNom() + " ajouté(s) au stock.");
  }

  @FXML
  void actionBoutonCreerConsommable(ActionEvent event) {
    Double prix = OutilsInterface
        .parserReel(entreePrixUnitaireConsommable.getText());
    Integer quantite = OutilsInterface
        .parserEntier(entreeQuantiteInitialeConsommable.getText());
    if (prix == null || quantite == null) {
      OutilsInterface.afficherErreur("Le prix unitaire doit être un nombre et "
          + "la quantité initiale un nombre entier.");
      return;
    }
    Consommable consommable = service.creerConsommable(
        entreeNomConsommable.getText().trim(),
        zoneTexteDescriptionConsommable.getText(), prix, quantite,
        entreeUniteConsommable.getText().trim(),
        checkboxSecableConsommable.isSelected());
    if (consommable == null) {
      OutilsInterface.afficherErreur("Consommable non créé : le nom est vide "
          + "ou déjà utilisé, l'unité est vide, le prix est négatif ou la "
          + "quantité initiale n'est pas strictement positive.");
      return;
    }
    afficherConsommables(service.recupererTousConsommables(),
        "Tous les consommables");
    listeConsommables.getSelectionModel().select(consommable);
    remplirConsommable(consommable);
    OutilsInterface.afficherInformation(
        "Consommable " + consommable.getNom() + " créé.");
  }

  @FXML
  void actionBoutonCreerEquipement(ActionEvent event) {
    Double prix = OutilsInterface.parserReel(entreePrixHoraireEquipement
        .getText());
    if (prix == null) {
      OutilsInterface.afficherErreur("Le prix horaire doit être un nombre.");
      return;
    }
    Equipement equipement = service.creerEquipement(
        entreeNomEquipement.getText().trim(),
        zoneTexteDescriptionEquipement.getText(),
        choiceboxCategorieEquipement.getValue(), prix);
    if (equipement == null) {
      OutilsInterface.afficherErreur("Équipement non créé : le nom est vide "
          + "ou déjà utilisé, la catégorie n'est pas choisie ou le prix est "
          + "négatif.");
      return;
    }
    synchro.ajouterEquipement(equipement);
    afficherEquipements(service.tousLesEquipements(),
        "Tous les équipements");
    listeEquipements.getSelectionModel().select(equipement);
    OutilsInterface
        .afficherInformation("Équipement " + equipement.getNom() + " créé.");
  }

  @FXML
  void actionBoutonEffacerMessage(ActionEvent event) {
    zoneTexteMessage.setText("");
  }

  @FXML
  void actionBoutonEnvoyerMessage(ActionEvent event) {
    String email = entreEmailUtilisateurMessage.getText().trim();
    String texte = zoneTexteMessage.getText();
    if (email.isEmpty()) {
      if (service.diffuserMessage(texte)) {
        OutilsInterface
            .afficherInformation("Message envoyé à tous les utilisateurs.");
      } else {
        OutilsInterface.afficherErreur("Le message est vide.");
      }
    } else if (service.envoyerMessage(texte, email)) {
      OutilsInterface.afficherInformation("Message envoyé à " + email + ".");
    } else {
      OutilsInterface.afficherErreur(
          "Message non envoyé : le message est vide ou l'utilisateur " + email
              + " n'existe pas.");
    }
  }

  @FXML
  void actionBoutonExecuterTacheSelectionnee(ActionEvent event) {
    Tache tache = tacheSelectionnee();
    if (tache == null) {
      return;
    }
    int code = service.executerTache(tache.getIdentifiant());
    switch (code) {
      case 0:
        listeTaches.refresh();
        OutilsInterface.afficherInformation("La tâche " + tache.getIdentifiant()
            + " a été exécutée. L'utilisateur en est informé par message.");
        break;
      case -1:
        OutilsInterface.afficherErreur("Exécution impossible maintenant : "
            + "l'heure courante doit être à moins de 5 minutes du début de la "
            + "tâche.");
        break;
      case -2:
        OutilsInterface.afficherErreur("Exécution impossible : la tâche n'est "
            + "pas prête (elle doit être planifiée, payée, avec des "
            + "consommables attendus tous réservés).");
        break;
      default:
        OutilsInterface.afficherErreur("Exécution impossible : la tâche "
            + "n'existe pas ou a déjà été exécutée.");
        break;
    }
  }

  @FXML
  void actionBoutonMessagesDejaLus(ActionEvent event) {
    listeMessages.getItems().setAll(service.recupererMessagesLus());
  }

  @FXML
  void actionBoutonMessagesNonLus(ActionEvent event) {
    listeMessages.getItems().setAll(service.recupererMessagesNonLus());
  }

  @FXML
  void actionBoutonParcourirPhotoEquipement(ActionEvent event) {
    Equipement equipement = equipementSelectionne();
    if (equipement == null) {
      return;
    }
    File fichier = OutilsInterface.choisirImage(fenetre());
    if (fichier != null) {
      ajouterPhoto(equipement, fichier.getPath());
    }
  }

  @FXML
  void actionSelectionConsommable(MouseEvent event) {
    Consommable consommable =
        listeConsommables.getSelectionModel().getSelectedItem();
    if (consommable != null) {
      remplirConsommable(consommable);
    }
  }

  @FXML
  void actionSelectionEquipement(MouseEvent event) {
    Equipement equipement =
        listeEquipements.getSelectionModel().getSelectedItem();
    if (equipement != null) {
      remplirEquipement(equipement);
    }
  }

  @FXML
  void actionSelectionMessage(MouseEvent event) {
    Message message = listeMessages.getSelectionModel().getSelectedItem();
    if (message == null) {
      return;
    }
    zoneTexteMessage.setText(message.getContenu());
    entreEmailUtilisateurMessage.setText(message.getExpediteur());
    Utilisateur emetteur = fablab.getUtilisateur(message.getExpediteur());
    if (emetteur == null) {
      entreeNomUtilisateurMessage.setText("");
      entreePrenomUtilisateurMessage.setText("");
    } else {
      entreeNomUtilisateurMessage.setText(emetteur.getInformations().getNom());
      entreePrenomUtilisateurMessage
          .setText(emetteur.getInformations().getPrenom());
    }
  }

  @FXML
  void actionSelectionTache(MouseEvent event) {
    if (!clicDansListe(event, listeTaches)) {
      return;
    }
    Tache tache = listeTaches.getSelectionModel().getSelectedItem();
    if (tache == null) {
      return;
    }
    entreeIdentifiantTache.setText(String.valueOf(tache.getIdentifiant()));
    entreEmailUtilisateurTache.setText(tache.getEmailCreateur());
    zoneTexteDescriptionTache.setText(tache.getDescription());
    if (tache.getDebut() == null) {
      entreeDateHeureTache.setText("");
      entreeDureeTache.setText("");
    } else {
      entreeDateHeureTache.setText(tache.getDebut().format(FORMAT_DATE_HEURE));
      entreeDureeTache.setText(String.valueOf(tache.getDuree()));
    }
  }

  @FXML
  void entreeFichierPhotoEquipement(ActionEvent event) {
    Equipement equipement = equipementSelectionne();
    if (equipement == null) {
      return;
    }
    String chemin = ((TextField) event.getSource()).getText().trim();
    ajouterPhoto(equipement, chemin);
  }

  @FXML
  void menuApropos(ActionEvent event) {
    OutilsInterface.afficherInformation("Gestion d'un fablab.\n"
        + "Projet de conception d'applications, L3 informatique, UBO.");
  }

  @FXML
  void menuCharger(ActionEvent event) {
    File fichier = OutilsInterface.choisirFichieraCharger(fenetre(),
        "Charger des données");
    if (fichier == null) {
      return;
    }
    try {
      sauvegarde.chargerDonnees(fichier.getPath());
    } catch (IOException e) {
      OutilsInterface.afficherErreur("Chargement impossible : "
          + e.getMessage());
      return;
    }
    synchro.recharger();
    reinitialiserAffichage();
    OutilsInterface.afficherInformation("Données chargées depuis "
        + fichier.getName() + ". Aucun utilisateur n'est connecté.");
  }

  @FXML
  void menuQuitter(ActionEvent event) {
    Platform.exit();
  }

  @FXML
  void menuSauvegarder(ActionEvent event) {
    File fichier = OutilsInterface.choisirFichieraSauvegarder(fenetre(),
        "Sauvegarder les données");
    if (fichier == null) {
      return;
    }
    try {
      sauvegarde.sauvegarderDonnees(fichier.getPath());
      OutilsInterface.afficherInformation("Données sauvegardées dans "
          + fichier.getName() + ".");
    } catch (IOException e) {
      OutilsInterface.afficherErreur("Sauvegarde impossible : "
          + e.getMessage());
    }
  }

  @FXML
  void initialize() {
    choiceboxCategorieEquipement.getItems().setAll(
        CategorieEquipement.values());
  }
}