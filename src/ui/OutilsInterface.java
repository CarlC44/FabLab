package ui;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;

/**
 * Outils partagés par les contrôleurs de l'interface graphique : popups,
 * sélection de fichiers, affichage d'images et lecture de nombres.
 */
public final class OutilsInterface {

  /**
   * Largeur par défaut d'une image affichée si le panneau n'en précise pas.
   */
  private static final double LARGEUR_DEFAUT = 270;

  /**
   * Hauteur par défaut d'une image affichée si le panneau n'en précise pas.
   */
  private static final double HAUTEUR_DEFAUT = 150;

  /**
   * Classe utilitaire : ne peut pas être instanciée.
   */
  private OutilsInterface() {}

  /**
   * Affiche une popup et attend sa fermeture.
   *
   * @param message le message à afficher
   * @param type le type de popup (information ou erreur)
   */
  private static void afficherPopup(String message, AlertType type) {
    Alert alert = new Alert(type);
    if (type == AlertType.ERROR) {
      alert.setTitle("Erreur");
    } else {
      alert.setTitle("Information");
    }
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.setResizable(true);
    alert.showAndWait();
  }

  /**
   * Affiche une popup d'information.
   *
   * @param message le message à afficher
   */
  public static void afficherInformation(String message) {
    afficherPopup(message, AlertType.INFORMATION);
  }

  /**
   * Affiche une popup d'erreur.
   *
   * @param message le message à afficher
   */
  public static void afficherErreur(String message) {
    afficherPopup(message, AlertType.ERROR);
  }

  /**
   * Ouvre une fenêtre de choix d'un fichier image.
   *
   * @param fenetre la fenêtre parente
   * @return le fichier choisi ou null si l'utilisateur annule
   */
  public static File choisirImage(Window fenetre) {
    FileChooser chooser = new FileChooser();
    chooser.setTitle("Choisir une image");
    chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
        "Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
    return chooser.showOpenDialog(fenetre);
  }

  /**
   * Ouvre une fenêtre de choix d'un fichier existant à charger.
   *
   * @param fenetre la fenêtre parente
   * @param titre le titre de la fenêtre de choix
   * @return le fichier choisi ou null si l'utilisateur annule
   */
  public static File choisirFichieraCharger(Window fenetre, String titre) {
    FileChooser chooser = new FileChooser();
    chooser.setTitle(titre);
    return chooser.showOpenDialog(fenetre);
  }

  /**
   * Ouvre une fenêtre de choix du fichier dans lequel sauvegarder.
   *
   * @param fenetre la fenêtre parente
   * @param titre le titre de la fenêtre de choix
   * @return le fichier choisi ou null si l'utilisateur annule
   */
  public static File choisirFichieraSauvegarder(Window fenetre, String titre) {
    FileChooser chooser = new FileChooser();
    chooser.setTitle(titre);
    chooser.setInitialFileName("fablab.dat");
    return chooser.showSaveDialog(fenetre);
  }

  /**
   * Affiche une image dans un panneau, en conservant ses proportions.
   *
   * @param panneau le panneau où afficher l'image
   * @param chemin le chemin du fichier image
   */
  public static void afficherImage(StackPane panneau, String chemin) {
    panneau.getChildren().clear();
    if (chemin == null) {
      return;
    }
    File fichier = new File(chemin);
    if (!fichier.isFile()) {
      return;
    }
    Image image = new Image(fichier.toURI().toString());
    if (image.isError()) {
      return;
    }
    ImageView vue = new ImageView(image);
    vue.setPreserveRatio(true);
    vue.setFitWidth(panneau.getPrefWidth() > 0 ? panneau.getPrefWidth()
        : LARGEUR_DEFAUT);
    vue.setFitHeight(panneau.getPrefHeight() > 0 ? panneau.getPrefHeight()
        : HAUTEUR_DEFAUT);
    panneau.getChildren().add(vue);
  }

  /**
   * Lit un nombre entier saisi par l'utilisateur.
   *
   * @param texte le texte saisi
   * @return l'entier ou null si le texte n'est pas un entier
   */
  public static Integer parserEntier(String texte) {
    if (texte == null) {
      return null;
    }
    try {
      return Integer.valueOf(texte.trim());
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /**
   * Lit un nombre réel saisi par l'utilisateur. La virgule est acceptée comme
   * séparateur décimal.
   *
   * @param texte le texte saisi
   * @return le réel ou null si le texte n'est pas un nombre
   */
  public static Double parserReel(String texte) {
    if (texte == null) {
      return null;
    }
    try {
      double valeur = Double.parseDouble(texte.trim().replace(',', '.'));
      if (Double.isNaN(valeur) || Double.isInfinite(valeur)) {
        return null;
      }
      return valeur;
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /**
   * Renvoie le début d'un jour (00h00), à utiliser comme début de période.
   *
   * @param jour le jour
   * @return la date et heure de début de journée ou null si le
   *         jour n'est pas défini
   */
  public static LocalDateTime debutJournee(LocalDate jour) {
    if (jour == null) {
      return null;
    }
    return jour.atStartOfDay();
  }

  /**
   * Renvoie la toute fin d'un jour (23h59), à utiliser comme fin de période
   * pour que les tâches de ce jour soient incluses.
   *
   * @param jour le jour
   * @return la date et heure de fin de journée ou null si le jour
   *         n'est pas défini
   */
  public static LocalDateTime finJournee(LocalDate jour) {
    if (jour == null) {
      return null;
    }
    return jour.atTime(LocalTime.MAX);
  }
}
