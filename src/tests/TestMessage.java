
package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.Message;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.Message Message}.
 *
 * @author Carl Chrys
 * @see fablab.Message
 */
class TestMessage {

  /**
   * Message d'un utilisateur.
   */
  private Message message;

  /**
   * Crée un message avant chaque test.
   */
  @BeforeEach
  void setUp() {
    message = new Message("luke@mail.fr", "gestionnaire", "Bonjour");
  }

  /**
   * Vérifie que l'expéditeur est correct.
   */
  @Test
  void testExpediteur() {
    assertEquals("luke@mail.fr", message.getExpediteur());
  }

  /**
   * Vérifie que le destinataire est correct.
   */
  @Test
  void testDestinataire() {
    assertEquals("gestionnaire", message.getDestinataire());
  }

  /**
   * Vérifie que le contenu est correct.
   */
  @Test
  void testContenu() {
    assertEquals("Bonjour", message.getContenu());
  }

  /**
   * Vérifie que la date du message existe.
   */
  @Test
  void testDate() {
    assertNotNull(message.getDate());
  }

  /**
   * Vérifie que la date du message est proche de l'heure actuelle.
   */
  @Test
  void testDateActuelle() {
    LocalDateTime maintenant = LocalDateTime.now();

    assertTrue(!message.getDate().isAfter(maintenant));
    assertTrue(message.getDate().isAfter(maintenant.minusSeconds(5)));
  }

  /**
   * Vérifie que le message est non lu lors de sa création.
   */
  @Test
  void testMessageNonLu() {
    assertTrue(!message.isLu());
  }

  /**
   * Vérifie que le message peut être marqué comme lu.
   */
  @Test
  void testMarquerCommeLu() {
    message.marquerCommeLu();

    assertTrue(message.isLu());
  }

  /**
   * Vérifie qu'un message reste lu après plusieurs appels.
   */
  @Test
  void testMarquerCommeLuPlusieursFois() {
    message.marquerCommeLu();
    message.marquerCommeLu();

    assertTrue(message.isLu());
  }

  /**
   * Vérifie que les informations restent identiques après lecture.
   */
  @Test
  void testInformationsApresLecture() {
    message.marquerCommeLu();

    assertEquals("luke@mail.fr", message.getExpediteur());
    assertEquals("gestionnaire", message.getDestinataire());
    assertEquals("Bonjour", message.getContenu());
  }

  /**
   * Vérifie que deux messages sont initialisés comme non lus.
   */
  @Test
  void testDeuxMessagesNonLus() {
    Message autre = new Message("test@mail.fr", "utilisateur", "Salut");

    assertTrue(!message.isLu());
    assertTrue(!autre.isLu());
  }

  /**
   * Vérifie que marquer un message comme lu ne modifie pas l'état d'un autre
   * message.
   */
  @Test
  void testLectureIndependante() {
    Message autre = new Message("test@mail.fr", "utilisateur", "Salut");

    message.marquerCommeLu();

    assertTrue(message.isLu());
    assertTrue(!autre.isLu());
  }

  /**
   * Vérifie que le texte affiché contient l'expéditeur et le contenu.
   */
  @Test
  void testToString() {
    assertTrue(message.toString().contains("luke@mail.fr"));
    assertTrue(message.toString().contains("Bonjour"));
  }
}
