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
 * Classe du contrôleur JavaFX pour la fenêtre gestionnaire. Il n'est pas utile
 * de commenter les attributs ni les méthodes.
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
  private ChoiceBox<?> choiceboxCategorieEquipement;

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
  private ListView<?> listeConsommables;

  @FXML
  private ListView<?> listeEquipements;

  @FXML
  private ListView<?> listeMessages;

  @FXML
  private ListView<?> listeTaches;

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
  void actionBoutonAfficherConsommablesUtilisablesEquipement(
      ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherEquipementNom(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherEquipementsCategorie(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherStatisitiques(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherTachesJour(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherTachesPeriode(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherTachesPeriodeFiltres(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherTousConsommables(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherTousEquipements(ActionEvent event) {

  }

  @FXML
  void actionBoutonAfficherToutesTaches(ActionEvent event) {

  }

  @FXML
  void actionBoutonAjouterConsommableEquipement(ActionEvent event) {

  }

  @FXML
  void actionBoutonChangerDateHeureCourante(ActionEvent event) {

  }

  @FXML
  void actionBoutonCommanderExemplairesConsommable(ActionEvent event) {

  }

  @FXML
  void actionBoutonCreerConsommable(ActionEvent event) {

  }

  @FXML
  void actionBoutonCreerEquipement(ActionEvent event) {

  }

  @FXML
  void actionBoutonEffacerMessage(ActionEvent event) {

  }

  @FXML
  void actionBoutonEnvoyerMessage(ActionEvent event) {

  }

  @FXML
  void actionBoutonExecuterTacheSelectionnee(ActionEvent event) {

  }

  @FXML
  void actionBoutonMessagesDejaLus(ActionEvent event) {

  }

  @FXML
  void actionBoutonMessagesNonLus(ActionEvent event) {

  }

  @FXML
  void actionBoutonParcourirPhotoEquipement(ActionEvent event) {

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
  void entreeFichierPhotoEquipement(ActionEvent event) {

  }

  @FXML
  void menuApropos(ActionEvent event) {

  }

  @FXML
  void menuCharger(ActionEvent event) {

  }

  @FXML
  void menuQuitter(ActionEvent event) {

  }

  @FXML
  void menuSauvegarder(ActionEvent event) {

  }

  @FXML
  void initialize() {

  }

}
