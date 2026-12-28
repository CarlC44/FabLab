package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.Message;
import fablab.OutilsMessages;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Vérifie le filtrage des messages et leur état après consultation. */
class TestOutilsMessages {

  /** Seuls les nouveaux messages sont retournés puis marqués comme lus. */
  @Test
  void testRecupererNonLus() {
    Message ancien = new Message("Léa", "Sam", "Bonjour");
    ancien.marquerCommeLu();
    Message nouveau = new Message("Léa", "Sam", "Merci");
    List<Message> messages = Arrays.asList(ancien, nouveau);

    List<Message> resultat = OutilsMessages.recupererNonLus(messages);
    assertEquals(1, resultat.size());
    assertSame(nouveau, resultat.get(0));
    assertTrue(nouveau.isLu());
    assertTrue(OutilsMessages.recupererNonLus(messages).isEmpty());
    assertEquals(2, OutilsMessages.recupererLus(messages).size());
  }

  /** Lire l'historique laisse les messages en attente dans leur état. */
  @Test
  void testRecupererLus() {
    Message lu = new Message("Sam", "Léa", "Bonjour");
    Message enAttente = new Message("Sam", "Léa", "À demain");
    lu.marquerCommeLu();
    List<Message> messages = Arrays.asList(lu, enAttente);

    List<Message> resultat = OutilsMessages.recupererLus(messages);
    assertEquals(1, resultat.size());
    assertSame(lu, resultat.get(0));
    assertFalse(enAttente.isLu());
  }
}
