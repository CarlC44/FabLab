package ui;

import fablab.CategorieEquipement;
import fablab.Consommable;
import fablab.Equipement;
import fablab.Fablab;
import fablab.InformationPersonnelle;
import fablab.Message;
import fablab.ServiceUtilisateur;
import fablab.Tache;
import java.io.File;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

/**
 * Controleur de l'interface utilisateur.
 *
 * @author anthony
 */
public class UtilisateurControleur {

  @FXML
  private ResourceBundle resources;

  @FXML
  private URL location;

  @FXML
  private CheckBox checkboxSecableConsommable;

  @FXML
  private ChoiceBox<CategorieEquipement> choiceboxCategorieEquipement;

  @FXML
  private TextField entreHeureTache;

  @FXML
  private TextField entreeAdresseUtilisateur;

  @FXML
  private TextField entreeAgeUtilisateur;

  @FXML
  private DatePicker entreeDateTache;

  @FXML
  private TextField entreeDureeTache;

  @FXML
  private TextField entreeEmailUtilisateur;

  @FXML
  private TextField entreeIdentifiantTache;

  @FXML
  private TextField entreeMinuteTache;

  @FXML
  private TextField entreeMotDePasseUtilisateur;

  @FXML
  private TextField entreeNomConsommable;

  @FXML
  private TextField entreeNomEquipement;

  @FXML
  private TextField entreeNomUtilisateur;

  @FXML
  private TextField entreePrenomUtilisateur;

  @FXML
  private TextField entreePrixHoraireEquipement;

  @FXML
  private TextField entreePrixTache;

  @FXML
  private TextField entreePrixUnitaireConsommable;

  @FXML
  private TextField entreeQuantiteInitialeConsommable;

  @FXML
  private TextField entreeQuantiteRequiseReserveeConsommable;

  @FXML
  private TextField entreeUniteConsommable;

  @FXML
  private Label labelListeConsommables;

  @FXML
  private Label labelListeEquipements;

  @FXML
  private ListView<Consommable> listeConsommables;

  @FXML
  private ListView<Equipement> listeEquipements;

  @FXML
  private ListView<Message> listeMessages;

  @FXML
  private ListView<Tache> listeTaches;

  @FXML
  private StackPane paneImageTache;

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
   * Les données du FabLab partagees avec le gestionnaire.
   */
  private Fablab fablab;

  /**
   * Le service utilise par l'utilisateur.
   */
  private ServiceUtilisateur service;

  /**
   * La synchronisation avec le calendrier.
   */
  private SynchroCalendrier synchro;

  /**
   * Reçoit les services et les données partagés par MainInterface.
   *
   * @param serviceUtilisateur service de l'utilisateur
   * @param fablabPartage fablab partagé avec le gestionnaire
   * @param synchroCalendrier synchronisation avec le calendrier
   */
  public void setServices(ServiceUtilisateur serviceUtilisateur,
      Fablab fablabPartage, SynchroCalendrier synchroCalendrier) {
    this.service = serviceUtilisateur;
    this.fablab = fablabPartage;
    this.synchro = synchroCalendrier;
  }

  /**
   * Initialise le contrôleur.
   */
  @FXML
  public void initialize() {
    if (choiceboxCategorieEquipement != null) {
      choiceboxCategorieEquipement.getItems()
          .setAll(CategorieEquipement.values());
    }
  }

  /**
   * Affiche une boite de dialogue.
   *
   * @param titre titre de la boite
   * @param message texte a afficher
   */
  private void afficherMessage(String titre, String message) {
    Alert boite = new Alert(Alert.AlertType.INFORMATION);
    boite.setTitle(titre);
    boite.setHeaderText(null);
    boite.setContentText(message);
    boite.showAndWait();
  }

  /**
   * Affiche une erreur.
   *
   * @param message texte de l'erreur
   */
  private void afficherErreur(String message) {
    Alert boite = new Alert(Alert.AlertType.ERROR);
    boite.setTitle("Erreur");
    boite.setHeaderText(null);
    boite.setContentText(message);
    boite.showAndWait();
  }

  /**
   * Recupere l'identifiant de la tache saisie.
   *
   * @return identifiant de la tache
   */
  private int recupererIdentifiantTache() {
    return Integer.parseInt(entreeIdentifiantTache.getText());
  }

  /**
   * Affiche les consommables attendus d'une tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAfficherConsommablesAttendusTache(
      ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();

      Map<Consommable, Integer> consommables =
          service.listeConsommablesAttendusTache(id);

      listeConsommables.getItems().setAll(consommables.keySet());

      afficherMessage("Consommables attendus", consommables.toString());
    } catch (Exception e) {
      afficherErreur("Impossible d'afficher les consommables.");
    }
  }

  /**
   * Affiche les consommables non reserves d'une tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAfficherConsommablesNonReservesTache(
      ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();

      Map<Consommable, Integer> consommables =
          service.consommablesNonReservesTache(id);

      listeConsommables.getItems().setAll(consommables.keySet());

      afficherMessage("Consommables non reserves", consommables.toString());
    } catch (Exception e) {
      afficherErreur("Impossible d'afficher les consommables.");
    }
  }

  /**
   * Affiche les consommables reserves d'une tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAfficherConsommablesReservesTache(
      ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();

      Map<Consommable, Integer> consommables =
          service.listeConsommableReservesTache(id);

      listeConsommables.getItems().setAll(consommables.keySet());

      afficherMessage("Consommables reserves", consommables.toString());
    } catch (Exception e) {
      afficherErreur("Impossible d'afficher les consommables.");
    }
  }

  /**
   * Affiche les consommables utilisables avec un equipement.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAfficherConsommablesUtilisablesEquipement(
      ActionEvent event) {
    try {
      Equipement equipement =
          listeEquipements.getSelectionModel().getSelectedItem();

      if (equipement == null) {
        equipement = service.equipementNom(entreeNomEquipement.getText());
      }

      if (equipement == null) {
        afficherErreur("Selectionnez un equipement.");
        return;
      }

      Set<Consommable> consommables =
          service.consommablesEquipement(equipement);

      listeConsommables.getItems().setAll(consommables);
    } catch (Exception e) {
      afficherErreur("Impossible d'afficher les consommables.");
    }
  }

  /**
   * Recherche un equipement par son nom.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAfficherEquipementNom(ActionEvent event) {
    Equipement equipement =
        service.equipementNom(entreeNomEquipement.getText());

    listeEquipements.getItems().clear();

    if (equipement != null) {
      listeEquipements.getItems().add(equipement);
    } else {
      afficherMessage("Recherche", "Aucun equipement trouve.");
    }
  }

  /**
   * Affiche les taches de l'utilisateur.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAfficherMesTaches(ActionEvent event) {
    try {
      Set<Tache> taches = service.recupererTachesUtilisateur(false);

      listeTaches.getItems().setAll(taches);
    } catch (Exception e) {
      afficherErreur("Impossible d'afficher les taches.");
    }
  }

  /**
   * Affiche une tache avec son identifiant.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAfficherTacheIdentifiant(ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();
      Tache tache = service.recupererTache(id);

      listeTaches.getItems().clear();

      if (tache != null) {
        listeTaches.getItems().add(tache);
      } else {
        afficherMessage("Recherche", "Tache introuvable.");
      }
    } catch (Exception e) {
      afficherErreur("Identifiant incorrect.");
    }
  }

  /**
   * Affiche tous les consommables.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAfficherTousConsommables(ActionEvent event) {
    Set<Consommable> consommables = service.tousLesConsommables();

    listeConsommables.getItems().setAll(consommables);
  }

  /**
   * Affiche tous les equipements.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAfficherTousEquipements(ActionEvent event) {
    Set<Equipement> equipements = service.tousLesEquipements();

    listeEquipements.getItems().setAll(equipements);
  }

  /**
   * Ajoute un consommable attendu a une tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAjouterConsommablesAttendusTache(ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();
      Consommable consommable =
          listeConsommables.getSelectionModel().getSelectedItem();

      if (consommable == null) {
        afficherErreur("Selectionnez un consommable.");
        return;
      }

      int quantite =
          Integer.parseInt(entreeQuantiteRequiseReserveeConsommable.getText());

      int resultat =
          service.ajouterConsommableAttenduTache(id, consommable, quantite);

      afficherMessage("Ajout", "Resultat : " + resultat);
    } catch (Exception e) {
      afficherErreur("Impossible d'ajouter ce consommable.");
    }
  }

  /**
   * Ajoute un consommable du stock a une tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAjouterConsommablesReservesTache(ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();
      Consommable consommable =
          listeConsommables.getSelectionModel().getSelectedItem();

      if (consommable == null) {
        afficherErreur("Selectionnez un consommable.");
        return;
      }

      int quantite =
          Integer.parseInt(entreeQuantiteRequiseReserveeConsommable.getText());

      int resultat =
          service.ajouterConsommableDuStockTache(id, consommable, quantite);

      afficherMessage("Reservation", "Resultat : " + resultat);
    } catch (Exception e) {
      afficherErreur("Impossible de reserver ce consommable.");
    }
  }

  /**
   * Annule une tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonAnnulerTache(ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();

      boolean resultat = service.annulerTache(id);

      if (resultat) {
        // Retirer la tâche du calendrier après son annulation.
        synchro.retirerTache(id);
        afficherMessage("Annulation", "Tache annulee.");
      } else {
        afficherErreur("La tache n'a pas pu etre annulee.");
      }
    } catch (Exception e) {
      afficherErreur("Impossible d'annuler la tache.");
    }
  }

  /**
   * Calcule le prix d'une tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonCalculerPrixTache(ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();
      double prix = service.calculerCoutTache(id);

      entreePrixTache.setText(String.valueOf(prix));
    } catch (Exception e) {
      afficherErreur("Impossible de calculer le prix.");
    }
  }

  /**
   * Connecte l'utilisateur.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonConnexion(ActionEvent event) {
    String email = entreeEmailUtilisateur.getText();
    String motDePasse = entreeMotDePasseUtilisateur.getText();

    if (service.connexion(email, motDePasse)) {
      afficherMessage("Connexion", "Connexion reussie.");
    } else {
      afficherErreur("Email ou mot de passe incorrect.");
    }
  }

  /**
   * Cree une nouvelle tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonCreerNouvelleTache(ActionEvent event) {
    try {
      Equipement equipement =
          listeEquipements.getSelectionModel().getSelectedItem();

      if (equipement == null) {
        afficherErreur("Selectionnez un equipement.");
        return;
      }

      String description = zoneTexteDescriptionTache.getText();

      int id = service.creerTache(equipement, description);

      if (id != -1) {
        entreeIdentifiantTache.setText(String.valueOf(id));
        afficherMessage("Creation", "Tache creee. Identifiant : " + id);
      } else {
        afficherErreur("La tache n'a pas pu etre creee.");
      }
    } catch (Exception e) {
      afficherErreur("Vous devez etre connecte pour creer une tache.");
    }
  }

  /**
   * Deconnecte l'utilisateur.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonDeconnexion(ActionEvent event) {
    try {
      service.deconnexion();
      afficherMessage("Deconnexion", "Deconnexion reussie.");
    } catch (Exception e) {
      afficherErreur("Aucun utilisateur n'est connecte.");
    }
  }

  /**
   * Efface le message saisi.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonEffacerMessage(ActionEvent event) {
    zoneTexteMessage.clear();
  }

  /**
   * Envoie un message au gestionnaire.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonEnvoyerMessage(ActionEvent event) {
    try {
      String message = zoneTexteMessage.getText();

      if (message.isEmpty()) {
        afficherErreur("Ecrivez un message.");
        return;
      }

      service.envoyerMessageGestionnaire(message);
      zoneTexteMessage.clear();

      afficherMessage("Message", "Message envoye.");
    } catch (Exception e) {
      afficherErreur("Impossible d'envoyer le message.");
    }
  }

  /**
   * Affiche les equipements d'une categorie.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonEquipementsCategorie(ActionEvent event) {
    CategorieEquipement categorie = choiceboxCategorieEquipement.getValue();

    if (categorie == null) {
      afficherErreur("Selectionnez une categorie.");
      return;
    }

    Set<Equipement> equipements = service.equipementsCategorie(categorie);

    listeEquipements.getItems().setAll(equipements);
  }

  /**
   * Inscrit un utilisateur.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonInscription(ActionEvent event) {
    try {
      String email = entreeEmailUtilisateur.getText();
      String motDePasse = entreeMotDePasseUtilisateur.getText();
      String nom = entreeNomUtilisateur.getText();
      String prenom = entreePrenomUtilisateur.getText();

      InformationPersonnelle information;

      if (entreeAdresseUtilisateur.getText().isEmpty()
          || entreeAgeUtilisateur.getText().isEmpty()) {
        information = new InformationPersonnelle(nom, prenom);
      } else {
        String adresse = entreeAdresseUtilisateur.getText();
        int age = Integer.parseInt(entreeAgeUtilisateur.getText());

        information = new InformationPersonnelle(nom, prenom, adresse, age);
      }

      int resultat = service.inscription(email, motDePasse, information);

      if (resultat == 0) {
        afficherMessage("Inscription", "Inscription reussie.");
      } else {
        afficherErreur("Inscription impossible. Code : " + resultat);
      }
    } catch (Exception e) {
      afficherErreur("Verifiez les informations saisies.");
    }
  }

  /**
   * Affiche les messages deja lus.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonMessagesDejaLus(ActionEvent event) {
    try {
      List<Message> messages = service.recupererMessagesLus();

      listeMessages.getItems().setAll(messages);
    } catch (Exception e) {
      afficherErreur("Impossible d'afficher les messages.");
    }
  }

  /**
   * Affiche les messages non lus.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonMessagesNonLus(ActionEvent event) {
    try {
      List<Message> messages = service.recupererMessagesNonLus();

      listeMessages.getItems().setAll(messages);
    } catch (Exception e) {
      afficherErreur("Impossible d'afficher les messages.");
    }
  }

  /**
   * Choisit une image pour une tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonParcouriImageTache(ActionEvent event) {
    FileChooser choixFichier = new FileChooser();
    choixFichier.setTitle("Choisir une image");

    File fichier = choixFichier
        .showOpenDialog(entreeIdentifiantTache.getScene().getWindow());

    if (fichier != null) {
      try {
        int id = recupererIdentifiantTache();

        int resultat = service.ajouterImageTache(id, fichier.getAbsolutePath());

        if (resultat == 0) {
          afficherMessage("Image", "Image ajoutee.");
        } else {
          afficherErreur("Impossible d'ajouter l'image. Code : " + resultat);
        }
      } catch (Exception e) {
        afficherErreur("Verifiez l'identifiant de la tache.");
      }
    }
  }

  /**
   * Valide et paie une tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonPayerValiderTache(ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();
      double prix = Double.parseDouble(entreePrixTache.getText());

      int resultat = service.validerEtPayerTache(id, prix);

      if (resultat == 0) {
        afficherMessage("Paiement", "Tache validee et payee.");
      } else {
        afficherErreur("Paiement impossible. Code : " + resultat);
      }
    } catch (Exception e) {
      afficherErreur("Verifiez l'identifiant et le prix.");
    }
  }

  /**
   * Planifie une tache.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonPlanifierTache(ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();

      if (entreeDateTache.getValue() == null) {
        afficherErreur("Choisissez une date.");
        return;
      }

      int heure = Integer.parseInt(entreHeureTache.getText());
      int minute = Integer.parseInt(entreeMinuteTache.getText());
      int duree = Integer.parseInt(entreeDureeTache.getText());

      LocalTime temps = LocalTime.of(heure, minute);
      LocalDateTime debut = LocalDateTime.of(entreeDateTache.getValue(), temps);

      int resultat = service.planifierTache(id, debut, duree);

      if (resultat == 0) {
        // Afficher le nouveau créneau, y compris en cas de report.
        Tache tache = fablab.getTache(id);
        synchro.afficherTache(tache);
        afficherMessage("Planification", "Tache planifiee.");
      } else {
        afficherErreur("Planification impossible. Code : " + resultat);
      }
    } catch (Exception e) {
      afficherErreur("Verifiez la date, l'heure et la duree.");
    }
  }

  /**
   * Verifie les consommables reserves.
   *
   * @param event evenement
   */
  @FXML
  private void actionBoutonVerifierConsommablesReservesTache(
      ActionEvent event) {
    try {
      int id = recupererIdentifiantTache();

      boolean resultat = service.verifierTousConsommablesReserves(id);

      if (resultat) {
        afficherMessage("Verification", "Tous les consommables sont reserves.");
      } else {
        afficherMessage("Verification", "Il manque des consommables.");
      }
    } catch (Exception e) {
      afficherErreur("Impossible de verifier les consommables.");
    }
  }

  /**
   * Affiche les informations d'un consommable selectionne.
   *
   * @param event evenement
   */
  @FXML
  private void actionSelectionConsommable(MouseEvent event) {
    Consommable consommable =
        listeConsommables.getSelectionModel().getSelectedItem();

    if (consommable != null) {
      entreeNomConsommable.setText(consommable.getNom());
      zoneTexteDescriptionConsommable.setText(consommable.getDescription());

      entreePrixUnitaireConsommable
          .setText(String.valueOf(consommable.getPrixExemplaire()));

      entreeQuantiteInitialeConsommable
          .setText(String.valueOf(consommable.getQuantiteInitiale()));

      entreeUniteConsommable.setText(consommable.getUnite());

      checkboxSecableConsommable.setSelected(consommable.isSecable());
    }
  }

  /**
   * Affiche les informations d'un equipement selectionne.
   *
   * @param event evenement
   */
  @FXML
  private void actionSelectionEquipement(MouseEvent event) {
    Equipement equipement =
        listeEquipements.getSelectionModel().getSelectedItem();

    if (equipement != null) {
      entreeNomEquipement.setText(equipement.getNom());

      zoneTexteDescriptionEquipement.setText(equipement.getDescription());

      entreePrixHoraireEquipement
          .setText(String.valueOf(equipement.getPrixHoraire()));

      labelListeEquipements.setText(String.valueOf(equipement.getCategorie()));
    }
  }

  /**
   * Affiche le contenu d'un message selectionne.
   *
   * @param event evenement
   */
  @FXML
  private void actionSelectionMessage(MouseEvent event) {
    Message message = listeMessages.getSelectionModel().getSelectedItem();

    if (message != null) {
      zoneTexteMessage.setText(message.getContenu());
    }
  }

  /**
   * Affiche les informations d'une tache selectionnee.
   *
   * @param event evenement
   */
  @FXML
  private void actionSelectionTache(MouseEvent event) {
    Tache tache = listeTaches.getSelectionModel().getSelectedItem();

    if (tache != null) {
      entreeIdentifiantTache.setText(String.valueOf(tache.getIdentifiant()));

      zoneTexteDescriptionTache.setText(tache.getDescription());

      if (tache.getDebut() != null) {
        entreeDateTache.setValue(tache.getDebut().toLocalDate());

        entreHeureTache.setText(String.valueOf(tache.getDebut().getHour()));

        entreeMinuteTache.setText(String.valueOf(tache.getDebut().getMinute()));
      }

      entreeDureeTache.setText(String.valueOf(tache.getDuree()));

      entreePrixTache.setText(String.valueOf(tache.getPrixPaye()));
    }
  }

  /**
   * Selectionne un fichier image pour une tache.
   *
   * @param event evenement
   */
  @FXML
  private void entreFichierImageTache(ActionEvent event) {
    actionBoutonParcouriImageTache(event);
  }
}
