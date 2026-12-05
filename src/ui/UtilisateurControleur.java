package ui;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

/**
 * Classe du contrôleur JavaFX pour la fenêtre utilisateur. Il n'est pas utile
 * de commenter les attributs ni les méthodes.
 */
public class UtilisateurControleur {

  @FXML
  private ResourceBundle resources;

  @FXML
  private URL location;

  @FXML
  private CheckBox checkboxSecableConsommable;

  @FXML
  private ChoiceBox<?> choiceboxCategorieEquipement;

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
  private ListView<?> listeConsommables;

  @FXML
  private ListView<?> listeEquipements;

  @FXML
  private ListView<?> listeMessages;

  @FXML
  private ListView<?> listeTaches;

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

  @FXML
  void actionBoutonAfficherConsommablesAttendusTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherConsommablesNonReservesTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherConsommablesReservesTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherConsommablesUtilisablesEquipement(
      ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherEquipementNom(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherMesTaches(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherTacheIdentifiant(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherTousConsommables(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherTousEquipements(ActionEvent event) {

  }

  @FXML
  void actionBoutonAjouterConsommablesAttendusTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonAjouterConsommablesReservesTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonAnnulerTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonCalculerPrixTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonConnexion(ActionEvent event) {

  }

  @FXML
  void actionBoutonCreerNouvelleTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonDeconnexion(ActionEvent event) {

  }

  @FXML
  void actionBoutonEffacerMessage(ActionEvent event) {

  }

  @FXML
  void actionBoutonEnvoyerMessage(ActionEvent event) {

  }

  @FXML
  void actionBoutonEquipementsCategorie(ActionEvent event) {

  }

  @FXML
  void actionBoutonInscription(ActionEvent event) {

  }

  @FXML
  void actionBoutonMessagesDejaLus(ActionEvent event) {

  }

  @FXML
  void actionBoutonMessagesNonLus(ActionEvent event) {

  }

  @FXML
  void actionBoutonParcouriImageTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonPayerValiderTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonPlanifierTache(ActionEvent event) {

  }

  @FXML
  void actionBoutonVerifierConsommablesReservesTache(ActionEvent event) {

  }

  @FXML
  void actionSelectionConsommable(MouseEvent event) {

  }

  @FXML
  void actionSelectionEquipement(MouseEvent event) {

  }

  @FXML
  void actionSelectionMessage(MouseEvent event) {

  }

  @FXML
  void actionSelectionTache(MouseEvent event) {

  }

  @FXML
  void entreFichierImageTache(ActionEvent event) {

  }

  @FXML
  void initialize() {

  }

}
