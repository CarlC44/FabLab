package ui;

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
   * Méthode qui intialise le calendrier avec des informations, pour illustrer
   * comment l'utiliser.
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
   * Méthode qui démarrre les 3 fenêtres de l'application. Peut être complété
   * pour faire le lien entre l'interface et le reste du code de l'application.
   */
  @Override
  public void start(Stage stage) throws Exception {
    this.startFenetreGestionnaire(stage);
    this.startFenetreUtilisateur();
    this.startFenetreCalendrier();

    // Commenter la ligne ci-dessous pour enlever l'appel de la méthode de test
    // du calendrier qui insère des équipements et des tâches
    this.testUtilisationCalendrier();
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
