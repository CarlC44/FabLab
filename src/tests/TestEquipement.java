
package tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fablab.CategorieEquipement;
import fablab.Consommable;
import fablab.Equipement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests JUnit de la classe {@link fablab.Equipement Equipement}.
 *
 * @author Yohann Guyot
 * @see fablab.Equipement
 */
class TestEquipement {

  /**
   * Un equipement basique.
   */
  private Equipement equipement;

  /**
   * Instancie un equipement basique pour les tests.
   *
   * @throws Exception ne peut pas être levée ici
   */
  @BeforeEach
  void setUp() throws Exception {
    equipement = new Equipement("Prusa MK4", "Imprimante 3D",
        CategorieEquipement.IMPRIMANTE_FILAMENT, 8.0);
  }

  /**
   * Vérifie que les paramètres du constructeur sont correctement gérés.
   */
  @Test
  void testConstructeur() {
    assertEquals("Prusa MK4", equipement.getNom());
    assertEquals(8.0, equipement.getPrixHoraire());
    assertNull(equipement.getPhoto());
    assertEquals("Imprimante 3D", equipement.getDescription());
    assertEquals(CategorieEquipement.IMPRIMANTE_FILAMENT,
        equipement.getCategorie());
  }

  /**
   * Vérifie l'ajout d'un consommable autorisé.
   */
  @Test
  void testAjoutConsommable() {
    Consommable c = new Consommable("PLA", "", 10, 100, "g", true);

    assertTrue(equipement.ajouterConsommableAutorise(c));
    assertEquals(1, equipement.getConsommablesAutorises().size());
  }

  /**
   * Vérifie l'ajout d'une photo.
   */
  @Test
  void testPhoto() {
    equipement.setPhoto("image.png");
    assertEquals("image.png", equipement.getPhoto());
  }

  /**
   * Vérifie que deux équipements ayant le même nom sont égaux.
   */
  @Test
  void testEqualsMemeNom() {
    Equipement autre = new Equipement("Prusa MK4", "Autre description",
        CategorieEquipement.IMPRIMANTE_FILAMENT, 15.0);

    assertEquals(equipement, autre);
  }

  /**
   * Vérifie que deux équipements ayant des noms différents ne sont pas égaux.
   */
  @Test
  void testEqualsNomDifferent() {
    Equipement autre = new Equipement("Prusa Mini", "Imprimante 3D",
        CategorieEquipement.IMPRIMANTE_FILAMENT, 8.0);

    assertFalse(equipement.equals(autre));
  }

  /**
   * Vérifie que equals retourne false avec null.
   */
  @Test
  void testEqualsNull() {
    assertFalse(equipement.equals(null));
  }

  /**
   * Vérifie que equals retourne false avec un autre type d'objet.
   */
  @Test
  void testEqualsAutreType() {
    assertFalse(equipement.equals("Prusa MK4"));
  }

  /**
   * Vérifie que deux équipements égaux ont le même hashCode.
   */
  @Test
  void testHashCode() {
    Equipement autre = new Equipement("Prusa MK4", "Autre description",
        CategorieEquipement.IMPRIMANTE_FILAMENT, 15.0);

    assertEquals(equipement.hashCode(), autre.hashCode());
  }

  /**
   * Vérifie qu'un consommable ne peut pas être ajouté deux fois.
   */
  @Test
  void testAjoutMemeConsommable() {
    Consommable c = new Consommable("PLA", "", 10, 100, "g", true);

    assertTrue(equipement.ajouterConsommableAutorise(c));
    assertFalse(equipement.ajouterConsommableAutorise(c));

    assertEquals(1, equipement.getConsommablesAutorises().size());
  }

  /**
   * Vérifie que plusieurs consommables peuvent être ajoutés.
   */
  @Test
  void testAjoutPlusieursConsommables() {
    Consommable c1 = new Consommable("PLA", "", 10, 100, "g", true);
    Consommable c2 = new Consommable("ABS", "", 15, 200, "g", true);

    assertTrue(equipement.ajouterConsommableAutorise(c1));
    assertTrue(equipement.ajouterConsommableAutorise(c2));

    assertEquals(2, equipement.getConsommablesAutorises().size());
  }

  /**
   * Vérifie que la modification de l'ensemble retourné ne modifie pas les
   * consommables de l'équipement.
   */
  @Test
  void testCopieConsommables() {
    Consommable c = new Consommable("PLA", "", 10, 100, "g", true);

    equipement.ajouterConsommableAutorise(c);
    equipement.getConsommablesAutorises().clear();

    assertEquals(1, equipement.getConsommablesAutorises().size());
  }

  /**
   * Vérifie que la photo peut être modifiée.
   */
  @Test
  void testModificationPhoto() {
    equipement.setPhoto("image1.png");
    equipement.setPhoto("image2.png");

    assertEquals("image2.png", equipement.getPhoto());
  }

  /**
   * Vérifie que le texte affiché pour un équipement est son nom.
   */
  @Test
  void testToString() {
    assertEquals("Prusa MK4", equipement.toString());
  }
}