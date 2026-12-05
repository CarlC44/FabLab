
package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.InformationPersonnelle;
import fablab.Message;
import fablab.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.Utilisateur Utilisateur}.
 *
 * @author Georgia Eraste
 * @see fablab.Utilisateur
 */
class TestUtilisateur {

  /**
   * Un utilisateur.
   */
  private Utilisateur utilisateur;

  /**
   * Instancie un utilisateur avec une information basique pour les tests.
   */
  @BeforeEach
  void setUp() {
    utilisateur = new Utilisateur("test@mail.fr", "1234",
        new InformationPersonnelle("Skywalker", "Luke"));
  }

  /**
   * Vérifie que l'email est correctement initialisé.
   */
  @Test
  void testEmail() {
    assertEquals("test@mail.fr", utilisateur.getEmail());
  }

  /**
   * Vérifie que les informations personnelles sont correctement initialisées.
   */
  @Test
  void testInformations() {
    assertEquals("Skywalker", utilisateur.getInformations().getNom());
    assertEquals("Luke", utilisateur.getInformations().getPrenom());
  }

  /**
   * Vérifie que la liste des messages est vide à la création.
   */
  @Test
  void testMessages() {
    assertTrue(utilisateur.getMessages().isEmpty());
  }

  /**
   * Vérifie que le mot de passe est correct.
   */
  @Test
  void testMotDePasseValide() {
    assertTrue(utilisateur.verifierMotDePasse("1234"));
  }

  /**
   * Vérifie que le mot de passe est incorrect.
   */
  @Test
  void testMotDePasseInvalide() {
    assertTrue(!utilisateur.verifierMotDePasse("abcd"));
  }

  /** ajout*/
  /**
   * Vérifie qu'une modification des informations est visible depuis
   * l'utilisateur.
   */
  @Test
  void testModificationInformations() {
    utilisateur.getInformations().setAge(22);
    assertEquals(22, utilisateur.getInformations().getAge());
  }

  /**
   * Vérifie qu'une modification de l'age depuis l'utilisateur.
   */
  @Test
  void testAgeNegative() {
    utilisateur.getInformations().setAge(-22);
    assertNotEquals(-22, utilisateur.getInformations().getAge());
  }

  /**
   * Vérifie qu'un message ajouté avec ajouterMessage est dans la liste.
   */
  @Test
  void testAjouterMessage() {
    Message message =
        new Message("gestionnaire", "test@mail.fr", "Bienvenue au fablab");
    utilisateur.getMessages().add(message);
    assertEquals(1, utilisateur.getMessages().size());
    assertSame(message, utilisateur.getMessages().get(0));
  }

  /**
   * Vérifie que deux utilisateurs d'emails différents sont différents.
   */
  @Test
  void testEqualsEmailDifferent() {
    Utilisateur autre = new Utilisateur("autre@mail.fr", "1234",
        new InformationPersonnelle("Skywalker", "Luke"));
    assertNotEquals(utilisateur, autre);
  }
  
  /**
   * Vérifie que deux utilisateurs de même email sont égaux.
   */
  @Test
  void testEqualsMemeEmail() {
    Utilisateur autre = new Utilisateur("test@mail.fr", "autreMdp",
        new InformationPersonnelle("Vador", "Dark"));
    assertEquals(utilisateur, autre);
  }
}
