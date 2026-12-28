package io;

import fablab.Fablab;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Sauvegarde et chargement des données de l'application dans un fichier, par
 * sérialisation de l'objet {@link Fablab Fablab}.
 */
public class SauvegardeFablab implements InterSauvegarde {

  /**
   * Les données de l'application.
   */
  private Fablab fablab;

  /**
   * Crée la sauvegarde pour un fablab.
   *
   * @param fablab les données à sauvegarder ou à remplir lors d'un chargement
   */
  public SauvegardeFablab(Fablab fablab) {
    this.fablab = fablab;
  }

  /**
   * Vérifie qu'un nom de fichier est utilisable.
   *
   * @param nomFichier le nom à vérifier
   * @throws IOException si le nom est null ou vide
   */
  private static void verifierNom(String nomFichier) throws IOException {
    if (nomFichier == null || nomFichier.trim().isEmpty()) {
      throw new IOException("Nom de fichier invalide.");
    }
  }

  @Override
  public void sauvegarderDonnees(String nomFichier) throws IOException {
    verifierNom(nomFichier);
    try (ObjectOutputStream sortie =
        new ObjectOutputStream(new FileOutputStream(nomFichier))) {
      sortie.writeObject(fablab);
    }
  }

  /**
   * Charge les données d'un fichier.
   * Les données actuelles ne sont remplacées que si le fichier est entièrement
   * lu et valide. Après le chargement, aucun utilisateur n'est connecté.
   *
   * @param nomFichier le fichier de sauvegarde
   * @throws IOException si le fichier est absent, illisible ou ne contient pas
   *         une sauvegarde du fablab
   */
  @Override
  public void chargerDonnees(String nomFichier) throws IOException {
    verifierNom(nomFichier);
    Object lu;
    try (ObjectInputStream entree =
        new ObjectInputStream(new FileInputStream(nomFichier))) {
      lu = entree.readObject();
    } catch (ClassNotFoundException e) {
      throw new IOException("Le fichier n'est pas une sauvegarde valide.", e);
    }
    if (!(lu instanceof Fablab)) {
      throw new IOException("Le fichier ne contient pas de sauvegarde du "
          + "fablab.");
    }
    fablab.remplacerPar((Fablab) lu);
    fablab.setUtilisateurConnecte(null);
  }
}
