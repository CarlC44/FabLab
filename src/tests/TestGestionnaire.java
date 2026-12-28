package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.Gestionnaire;
import fablab.Message;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.Gestionnaire Gestionnaire} et de la
 * classe utilitaire {@link fablab.OutilsMessages OutilsMessages}.
 *
 * @author Yohann Guyot
 * @see fablab.Gestionnaire
 * @see fablab.OutilsMessages
 */
class TestGestionnaire {

  /**
   * Un gestionnaire.
   */
  private Gestionnaire gestionnaire;

  /**
   * Le premier message reçu.
   */
  private Message premier;

  /**
   * Le 2ème message reçu.
   */
  private Message second;

  /**
   * Instancie un gestionnaire qui a reçu deux messages.
   *
   * @throws Exception ne peut pas être levée ici
   */
  @BeforeEach
  void setUp() throws Exception {
    gestionnaire = new Gestionnaire();
    premier = new Message("a@mail.fr", Gestionnaire.NOM, "Un");
    second = new Message("b@mail.fr", Gestionnaire.NOM, "Deux");
    gestionnaire.ajouterMessage(premier);
    gestionnaire.ajouterMessage(second);
  }

  /**
   * Vérifie qu'un nouveau gestionnaire n'a aucun message.
   */
  @Test
  void testMessagesVides() {
    assertTrue(new Gestionnaire().getMessages().isEmpty());
  }

  /**
   * Vérifie l'ajout des messages.
   */
  @Test
  void testAjouterMessage() {
    assertEquals(2, gestionnaire.getMessages().size());
    assertSame(premier, gestionnaire.getMessages().get(0));
  }

  /**
   * Vérifie que les messages non lus sont renvoyés dans l'ordre (ancien puis récent).
   */
  @Test
  void testMessagesNonLusOrdonnes() {
    List<Message> nonLus = gestionnaire.recupererMessagesNonLus();
    assertEquals(2, nonLus.size());
    assertSame(premier, nonLus.get(0));
    assertSame(second, nonLus.get(1));
  }

  /**
   * Vérifie que les messages récupérés comme non lus sont ensuite lus.
   */
  @Test
  void testMessagesDeviennentLus() {
    gestionnaire.recupererMessagesNonLus();
    premier.isLu();
    second.isLu();
    assertTrue(gestionnaire.recupererMessagesNonLus().isEmpty());
    assertEquals(2, gestionnaire.recupererMessagesLus().size());
  }

  /**
   * Vérifie qu'avant toute lecture, aucun message n'est considéré comme lu.
   */
  @Test
  void testAucunMessageLu() {
    assertTrue(gestionnaire.recupererMessagesLus().isEmpty());
  }

  /**
   * Vérifie qu'un message déjà lu n'est plus dans les non lus.
   */
  @Test
  void testMessagePartiellementLu() {
    premier.marquerCommeLu();
    List<Message> nonLus = gestionnaire.recupererMessagesNonLus();
    assertEquals(1, nonLus.size());
    assertSame(second, nonLus.get(0));
    assertEquals(2, gestionnaire.recupererMessagesLus().size());
  }
}
