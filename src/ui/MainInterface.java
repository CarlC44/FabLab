package ui;

import fablab.Fablab;
import fablab.ServiceGestionnaire;
import fablab.ServiceUtilisateur;
import io.SauvegardeFablab;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Classe exécutable qui lance l'interface graphique de l'application avec 3
 * fenêtres : utilisateur, gestionnaire et calendrier.
 *
 * @author Eric Cariou
 */
public class MainInterface extends Application {

  /**
   * Le contenu du calendrier qui est affiché. Déclaré en public et static pour
   * pouvoir être utilisé plus facilement à partir d'une autre classe.
   */
  public static final CalendrierEquipement calendrier;

  static {
    calendrier = new CalendrierEquipement();
  }

  /**
   * Les données de l'application, partagées par les deux fenêtres.
   */
  private Fablab fablab;

  /**
   * Les services du gestionnaire.
   */
  private ServiceGestionnaire serviceGestionnaire;

  /**
   * Les services de l'utilisateur.
   */
  private ServiceUtilisateur serviceUtilisateur;

  /**
   * Le service de sauvegarde et de chargement des données.
   */
  private SauvegardeFablab sauvegarde;

  /**
   * La synchronisation entre les données et le calendrier graphique.
   */
  private SynchroCalendrier synchro;

  /**
   * Méthode qui intialise le calendrier avec des informations, pour illustrer
   * comment l'utiliser. Elle n'est plus appelée par l'application.
   */
  public void testUtilisationCalendrier() {

    // ajout de deux équipements
    calendrier.ajouterEquipement("Imprimante Bambu Lab F1");
    calendrier.ajouterEquipement("Découpeuse Laser X400");

    // positionne la date et heure affichées dans le calendrier
    LocalDateTime date = LocalDateTime.now();
    if (date.getHour() < 9 || date.getHour() > 18) {
      date = date.withHour(12);
    }
    calendrier.changerDateHeure(date);

    // ajoute 2 tâches
    calendrier.ajouterTache(1, "Tux en 3D", "Roger", "Imprimante Bambu Lab F1",
        date, 100,
        "Impression du Tux de Linux en 3 couleurs (blanc, noir et orange). "
            + "La statuette a une hauteur de 25 cm pour une largeur de 12 cm.");
    calendrier.ajouterTache(2, "Danseuse", "Simone", "Découpeuse Laser X400",
        date.plusDays(1).plusMinutes(200), 100,
        "Danseuse de l'opéra gravée sur une plaque en métal argenté.");

    // déplace une tâche
    calendrier.deplacerTache(1, date.minusDays(1).minusHours(1));

    // supprime une tâche
    calendrier.supprimerTache(2);
  }

  /**
   * Crée les données de l'application et les services qui les utilisent.
   */
  private void initialiserServices() {
    fablab = new Fablab();
    serviceGestionnaire = new ServiceGestionnaire(fablab);
    serviceUtilisateur = new ServiceUtilisateur(fablab);
    sauvegarde = new SauvegardeFablab(fablab);
    synchro = new SynchroCalendrier(fablab, calendrier);
  }

  /**
   * Affiche la fenêtre du calendrier d'utilisation des équipements.
   */
  public void startFenetreCalendrier() throws Exception {

    try {
      Stage stage = new Stage();

      calendrier.afficherFenetre(1200, 750, stage);

    } catch (Exception e) {
      System.err
          .println("Erreur au chargement de la fenêtre du calendrier: " + e);
    }
  }

  /**
   * Affiche la fenêtre du gestionnaire.
   *
   * @param primaryStage le paramètre passé par JavaFX pour la fenêtre
   *        principale
   */
  public void startFenetreGestionnaire(Stage primaryStage) {
    try {
      URL url = getClass().getResource("gestionnaire.fxml");
      FXMLLoader fxmlLoader = new FXMLLoader(url);
      VBox root = (VBox) fxmlLoader.load();

      GestionnaireControleur controleur = fxmlLoader.getController();
      controleur.setServices(serviceGestionnaire, sauvegarde, fablab, synchro);

      Scene scene = new Scene(root, 1220, 720);

      primaryStage.setScene(scene);
      primaryStage.setResizable(true);
      primaryStage.setTitle("Gestionnaire du fablab");
      primaryStage.show();

    } catch (IOException e) {
      System.err
          .println("Erreur au chargement de la fenêtre du gestionnaire : " + e);
    }
  }

  /**
   * Affiche la fenêtre de l'utilisateur.
   */
  public void startFenetreUtilisateur() {
    try {
      URL url = getClass().getResource("utilisateur.fxml");
      FXMLLoader fxmlLoader = new FXMLLoader(url);
      VBox root = (VBox) fxmlLoader.load();

      UtilisateurControleur controleur = fxmlLoader.getController();
      controleur.setServices(serviceUtilisateur, fablab, synchro);

      Scene scene = new Scene(root, 1220, 690);

      Stage stage = new Stage();
      stage.setResizable(true);
      stage.setTitle("Utilisateur du fablab");

      stage.setScene(scene);
      stage.show();

    } catch (IOException e) {
      System.err.println(
          "Erreur au chargement de la fenêtre de l'utilisateur : " + e);
    }
  }

  /**
   * Méthode qui démarrre les 3 fenêtres de l'application après avoir créé les
   * données et les services, puis les avoir donnés aux deux contrôleurs.
   */
  @Override
  public void start(Stage stage) throws Exception {
    this.initialiserServices();
    this.startFenetreGestionnaire(stage);
    this.startFenetreUtilisateur();
    this.startFenetreCalendrier();
  }

  /**
   * Méthode principale qui lance l'application en affichant les trois fenêtres.
   *
   * @param args non utilisés ici
   */
  public static void main(String[] args) {
    launch(args);
  }
}
