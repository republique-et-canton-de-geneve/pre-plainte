package ch.ge.police.core.domain.model.event.vol.common;

import ch.ge.police.core.domain.model.common.RipolCode;
import ch.ge.police.core.domain.model.common.error.ValidationMetierException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObjetIncidentTest {

  private static final RipolCode SUISSE = new RipolCode("8100", "Suisse");
  private static final RipolCode FRANCE = new RipolCode("8212", "France");

  @Test
  void shouldTreatPlaqueAsNonVehicleEvenWhenVehicleFlagIsTrue() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .isVehicle(true)
      .plaquePays(SUISSE)
      .plaqueNumero("GE123456")
      .build();

    assertFalse(objet.isVehicleType());
  }

  @Test
  void shouldNotTreatIdentityDocumentCodeAsVehicle() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("documents")
      .sousCategorie("papiers_identite")
      .type(new RipolCode("200300", "Passeport"))
      .build();

    assertFalse(objet.isVehicleType());
  }

  @ParameterizedTest
  @ValueSource(strings = {
    "  CARTE D’IDENTITÉ suisse  ",
    "Carte d'identite étrangère",
    "Passeport suisse",
    "Permis de travail frontalier"
  })
  void shouldRecognizeIdentifiableDocumentByLabel(String libelle) {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("documents")
      .type(new RipolCode("200300", libelle))
      .build();

    assertTrue(objet.isIdentifiableDocument());
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"Permis de conduire", "Copie de passeport"})
  void shouldRejectNonIdentifiableDocumentLabel(String libelle) {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("documents")
      .type(new RipolCode("200300", libelle))
      .build();

    assertFalse(objet.isIdentifiableDocument());
  }

  @Test
  void shouldNotRecognizeIdentifiableDocumentWithoutType() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("documents")
      .build();

    assertFalse(objet.isIdentifiableDocument());
  }

  @Test
  void shouldIdentifyPhoneAndTabletOnlyWhenImeiIsPresent() {
    ObjetIncident telephone = ObjetIncident.builder()
      .categorieObjet("telephone")
      .type(new RipolCode("713103", "Téléphone mobile"))
      .numeroIMEI("356938035643809")
      .build();
    ObjetIncident telephoneSansImei = ObjetIncident.builder()
      .categorieObjet("telephone")
      .type(new RipolCode("713103", "Téléphone mobile"))
      .numeroSerie("SER-TEL")
      .build();
    ObjetIncident tablette = ObjetIncident.builder()
      .categorieObjet("informatique")
      .type(new RipolCode("724100", "Tablette"))
      .numeroIMEI("490154203237518")
      .build();

    assertTrue(telephone.isIdentifiedObject());
    assertFalse(telephoneSansImei.isIdentifiedObject());
    assertTrue(tablette.isIdentifiedObject());
  }

  @Test
  void shouldIdentifyWatchOrJewelryOnlyWhenSerialIsPresent() {
    ObjetIncident montre = ObjetIncident.builder()
      .categorieObjet("bijoux")
      .type(new RipolCode("320100", "Montre"))
      .numeroSerie("SER-MONTRE")
      .build();
    ObjetIncident bague = ObjetIncident.builder()
      .categorieObjet("bijoux")
      .type(new RipolCode("350100", "Bague"))
      .gravure("initiales")
      .build();

    assertTrue(montre.isIdentifiedObject());
    assertFalse(bague.isIdentifiedObject());
  }

  @Test
  void shouldIdentifyComputerOrLandlineOnlyWhenSerialIsPresent() {
    ObjetIncident ordinateur = ObjetIncident.builder()
      .categorieObjet("informatique")
      .type(new RipolCode("722100", "Ordinateur portable"))
      .numeroSerie("SER-PC")
      .build();
    ObjetIncident ordinateurSansSerie = ObjetIncident.builder()
      .categorieObjet("informatique")
      .type(new RipolCode("721100", "Ordinateur fixe"))
      .build();
    ObjetIncident telephoneFixe = ObjetIncident.builder()
      .categorieObjet("telephone")
      .type(new RipolCode("713001", "Téléphone fixe"))
      .numeroSerie("SER-FIXE")
      .build();

    assertTrue(ordinateur.isIdentifiedObject());
    assertFalse(ordinateurSansSerie.isIdentifiedObject());
    assertTrue(telephoneFixe.isIdentifiedObject());
  }

  @Test
  void shouldNotIdentifyClothingEvenWhenSerialIsPresent() {
    ObjetIncident veste = ObjetIncident.builder()
      .categorieObjet("vetements")
      .type(new RipolCode("030100", "Veste"))
      .numeroSerie("SER-VESTE")
      .build();

    assertFalse(veste.isIdentifiedObject());
  }

  @Test
  void shouldNotRecognizePassportOutsideDocumentCategory() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("vehicule")
      .type(new RipolCode("200300", "Passeport"))
      .build();

    assertFalse(objet.isIdentifiableDocument());
  }

  @Test
  void shouldAcceptSwissPlate() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .plaquePays(SUISSE)
      .plaqueNumero("GE 123456")
      .build();

    assertDoesNotThrow(objet::champsObligatoire);
  }

  @Test
  void shouldRejectInvalidSwissPlate() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .plaquePays(SUISSE)
      .plaqueNumero("123GE")
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldAcceptFrenchSivPlate() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .plaquePays(FRANCE)
      .plaqueNumero("AA-123-AA")
      .build();

    assertDoesNotThrow(objet::champsObligatoire);
  }

  @Test
  void shouldAcceptFrenchFniPlate() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .plaquePays(FRANCE)
      .plaqueNumero("123 ABC 75")
      .build();

    assertDoesNotThrow(objet::champsObligatoire);
  }

  @Test
  void shouldRejectInvalidFrenchPlate() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .plaquePays(FRANCE)
      .plaqueNumero("INVALID")
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldAcceptInternationalPlate() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .plaquePays(new RipolCode("9999", "Autre"))
      .plaqueNumero("ABC123XYZ")
      .build();

    assertDoesNotThrow(objet::champsObligatoire);
  }

  @Test
  void shouldRejectInvalidInternationalPlate() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .plaquePays(new RipolCode("9999", "Autre"))
      .plaqueNumero("ABC-123")
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldRejectPlaqueWithoutPlateNumber() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .plaquePays(SUISSE)
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldRejectPlaqueWithoutPlateCountry() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .plaqueNumero("GE123456")
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldAcceptDocumentWithoutColour() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("documents")
      .type(new RipolCode("200300", "Passeport"))
      .build();

    assertDoesNotThrow(objet::champsObligatoire);
  }

  @Test
  void shouldRejectObjectWithoutType() {
    ObjetIncident objet = ObjetIncident.builder()
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldAcceptObjectWithoutDescriptionWhenImeiUnknown() {
    ObjetIncident objet = ObjetIncident.builder()
      .type(new RipolCode("713103", "Telephone mobile"))
      .couleur(new RipolCode("123", "Blanc"))
      .numeroIMEIInconnu(true)
      .build();

    assertDoesNotThrow(objet::champsObligatoire);
  }

  @Test
  void shouldRejectMobilePhoneWithoutImei() {
    ObjetIncident objet = ObjetIncident.builder()
      .type(new RipolCode("713103", "Telephone mobile"))
      .numeroIMEIInconnu(false)
      .numeroIMEI(null)
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldAcceptValidImei() {
    ObjetIncident objet = ObjetIncident.builder()
      .type(new RipolCode("713103", "Telephone mobile"))
      .couleur(new RipolCode("123", "Blanc"))
      .numeroIMEI("123456789012345")
      .build();

    assertDoesNotThrow(objet::champsObligatoire);
  }

  @Test
  void shouldRejectInvalidImeiFormat() {
    ObjetIncident objet = ObjetIncident.builder()
      .type(new RipolCode("713103", "Telephone mobile"))
      .numeroIMEI("IMEI123")
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldRejectVehicleWithoutBrandOrModel() {
    ObjetIncident objet = ObjetIncident.builder()
      .isVehicle(true)
      .type(new RipolCode("200", "Velo"))
      .categorieObjet("vehicule")
      .plaqueNumero("GE123456")
      .plaquePays(SUISSE)
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldAcceptVehicleWithBrandAndModel() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("vehicule")
      .sousCategorie("voitures")
      .isVehicle(true)
      .type(new RipolCode("200", "Velo"))
      .fabricant(new RipolCode("TREK", "Trek"))
      .modele(new RipolCode("DOMANE", "Domane"))
      .couleur(new RipolCode("123", "Blanc"))
      .plaquePays(SUISSE)
      .plaqueCanton(new RipolCode("GE", "Genève"))
      .plaqueNumero("GE 123456")
      .build();

    assertDoesNotThrow(objet::champsObligatoire);
  }

  @Test
  void shouldRejectVehicleWithOtherBrandOrModelWithoutPrecision() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("vehicule")
      .isVehicle(true)
      .type(new RipolCode("200", "Velo"))
      .fabricant(new RipolCode("AUTRE", "Autre"))
      .modele(new RipolCode("AUTRE", "Autre"))
      .plaqueNumero("GE123456")
      .plaquePays(SUISSE)
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldAcceptVehicleWithOtherBrandAndModelPrecision() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("vehicule")
      .sousCategorie("voitures")
      .isVehicle(true)
      .type(new RipolCode("200", "Velo"))
      .fabricant(new RipolCode("AUTRE", "Autre"))
      .fabricantAutre("Marque custom")
      .modele(new RipolCode("AUTRE", "Autre"))
      .modeleAutre("Modele custom")
      .couleur(new RipolCode("123", "Blanc"))
      .plaquePays(SUISSE)
      .plaqueCanton(new RipolCode("GE", "Genève"))
      .plaqueNumero("GE 123456")
      .build();

    assertDoesNotThrow(objet::champsObligatoire);
  }

  @Test
  void shouldReturnAssureurLabel() {
    ObjetIncident objet = ObjetIncident.builder()
      .assureur(new RipolCode("AXA", "AXA Assurance"))
      .build();

    assertEquals("AXA Assurance", objet.resolveAssureurNom());
  }

  @Test
  void shouldPreferAssureurAutre() {
    ObjetIncident objet = ObjetIncident.builder()
      .assureurAutre("  Mon assureur  ")
      .assuranceAucune(false)
      .build();

    assertEquals("Mon assureur", objet.resolveAssureurNom());
  }

  @Test
  void shouldReturnNullWhenNoInsurance() {
    ObjetIncident objet = ObjetIncident.builder()
      .assuranceAucune(true)
      .assureur(new RipolCode("AXA", "AXA"))
      .build();

    assertNull(objet.resolveAssureurNom());
  }

  @Test
  void shouldBeVehicleWhenCategoryIsVehicle() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("vehicule")
      .build();

    assertTrue(objet.isVehicleType());
  }

  @Test
  void shouldNotBeVehicleWhenCategoryIsPlaque() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("plaque")
      .build();

    assertFalse(objet.isVehicleType());
  }

  @Test
  void shouldRejectVehicleWithoutBrand() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("vehicule")
      .sousCategorie("voitures")
      .isVehicle(true)
      .type(new RipolCode("200", "Voiture"))
      .modele(new RipolCode("MODEL", "Model"))
      .plaquePays(SUISSE)
      .plaqueCanton(new RipolCode("GE", "Genève"))
      .plaqueNumero("GE 123456")
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldRejectVehicleWithOtherBrandWithoutBrandPrecision() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("vehicule")
      .sousCategorie("voitures")
      .isVehicle(true)
      .type(new RipolCode("200", "Voiture"))
      .fabricant(new RipolCode("AUTRE", "Autre"))
      .plaquePays(SUISSE)
      .plaqueCanton(new RipolCode("GE", "Genève"))
      .plaqueNumero("GE 123456")
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }

  @Test
  void shouldAcceptVehicleWithModelAutreOnly() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("vehicule")
      .sousCategorie("voitures")
      .isVehicle(true)
      .type(new RipolCode("200", "Voiture"))
      .couleur(new RipolCode("123", "Blanc"))
      .fabricant(new RipolCode("BMW", "BMW"))
      .modeleAutre("Modele personnalisé")
      .plaquePays(SUISSE)
      .plaqueCanton(new RipolCode("GE", "Genève"))
      .plaqueNumero("GE 123456")
      .build();

    assertDoesNotThrow(objet::champsObligatoire);
  }

  @Test
  void shouldRejectVehicleWithoutModelAndModelAutre() {
    ObjetIncident objet = ObjetIncident.builder()
      .categorieObjet("vehicule")
      .sousCategorie("voitures")
      .isVehicle(true)
      .type(new RipolCode("200", "Voiture"))
      .fabricant(new RipolCode("BMW", "BMW"))
      .plaquePays(SUISSE)
      .plaqueCanton(new RipolCode("GE", "Genève"))
      .plaqueNumero("GE 123456")
      .build();

    assertThrows(ValidationMetierException.class, objet::champsObligatoire);
  }
}
