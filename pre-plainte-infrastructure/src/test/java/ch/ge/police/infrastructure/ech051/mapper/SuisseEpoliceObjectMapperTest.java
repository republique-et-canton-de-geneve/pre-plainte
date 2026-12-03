package ch.ge.police.infrastructure.ech051.mapper;

import ch.ge.police.core.domain.model.common.Adresse;
import ch.ge.police.core.domain.model.common.RipolCode;
import ch.ge.police.core.domain.model.event.IncidentBase;
import ch.ge.police.core.domain.model.event.cybercrime.Cybercrime;
import ch.ge.police.core.domain.model.event.cybercrime.common.AchatNonRecu;
import ch.ge.police.core.domain.model.event.cybercrime.common.TypeCybercrime;
import ch.ge.police.core.domain.model.event.dommagematerial.DommageMateriel;
import ch.ge.police.core.domain.model.event.vol.Vol;
import ch.ge.police.core.domain.model.event.vol.common.ObjetIncident;
import ch.ge.police.core.domain.model.informationspersonnelles.InformationsPersonnelles;
import ch.ge.police.core.domain.model.informationspersonnelles.common.LienAvecPersonne;
import ch.ge.police.core.domain.model.informationspersonnelles.common.Organisation;
import ch.ge.police.core.domain.model.informationspersonnelles.common.Tiers;
import ch.ge.police.core.domain.model.informationspersonnelles.common.TitreSejour;
import ch.ge.police.core.domain.model.informationspersonnelles.common.TypeDocumentIdentite;
import ch.ge.police.infrastructure.ech051.Ech051Constants;
import ch.ge.police.infrastructure.ech051.dto.Ech0051DocumentPayload.Identification;
import ch.ge.police.infrastructure.ech051.dto.Ech0051DocumentPayload.ObjectItem;
import ch.ge.police.infrastructure.ech051.dto.Ech0051DocumentPayload.RipolLocation;
import ch.ge.police.infrastructure.ech051.dto.Ech0051DocumentPayload.RipolReference;
import ch.ge.police.infrastructure.ech051.dto.Ech0051DocumentPayload.VehicleItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.ge.police.infrastructure.ech051.Ech051Constants.RipolSourceTables.COULEUR_VEHICULE;
import static ch.ge.police.infrastructure.ech051.Ech051Constants.RipolSourceTables.OBJET_COULEUR;
import static ch.ge.police.infrastructure.ech051.Ech051Constants.RipolSourceTables.OBJET_MARQUE;
import static ch.ge.police.infrastructure.ech051.Ech051Constants.RipolSourceTables.OBJET_MODELE;
import static ch.ge.police.infrastructure.ech051.Ech051Constants.RipolSourceTables.PKS_AUFENTHALT;
import static ch.ge.police.infrastructure.ech051.Ech051Constants.RipolSourceTables.PLAQUE_CANTON;
import static ch.ge.police.infrastructure.ech051.Ech051Constants.RipolSourceTables.PLAQUE_PAYS;
import static ch.ge.police.infrastructure.ech051.Ech051Constants.RipolSourceTables.TYPE_OBJET;
import static ch.ge.police.infrastructure.ech051.Ech051Constants.RipolSourceTables.TYPE_VEHICULE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SuisseEpoliceObjectMapperTest {

  private SuisseEpoliceObjectMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new SuisseEpoliceObjectMapper();
  }

  @Test
  void shouldBuildObjectsFromVolForNonVehicleObjects() {
    Vol vol = mock(Vol.class);
    ObjetIncident object = mockObjet(false);
    when(vol.getObjetsVoles()).thenReturn(List.of(object));

    List<ObjectItem> result = mapper.buildObjectsFromIncident(vol);

    assertEquals(1, result.size());
    ObjectItem item = result.get(0);
    assertEquals(Ech051Constants.OBJECT_KEY_TIERS, item.getKey());
    assertEquals("1500", item.getRealValue());
    assertEquals("SER123", item.getNumeroSerie());
    assertEquals("GRAV123", item.getGravure());
    assertNotNull(item.getTypeOfObject());
    assertNotNull(item.getFabricant());
    assertNotNull(item.getModele());
    assertNotNull(item.getCouleur());
    assertNotNull(item.getCouleurSecondaire());
    assertNotNull(item.getIdentification());
    assertTrue(item.getAdditionalInformation().startsWith("Autre indications;"));
    assertTrue(item.getAdditionalInformation().contains("Numéro de cadre inconnu: oui"));
    assertTrue(item.getAdditionalInformation().contains("Numéro de châssis (VIN) inconnu: oui"));
    assertFalse(item.getAdditionalInformation().contains("Numéro de plaque"));
  }

  @Test
  void shouldAssignDistinctXmlKeysForMultipleNonVehicleObjectsFromVol() {
    Vol vol = mock(Vol.class);
    ObjetIncident o1 = mockObjet(false);
    ObjetIncident o2 = mock(ObjetIncident.class);
    when(o2.isVehicleType()).thenReturn(false);
    when(o2.isIdentifiedObject()).thenReturn(true);
    when(o2.getTypeCode()).thenReturn("TYPE2");
    when(o2.getTypeLabel()).thenReturn("Type 2");
    when(o2.isNumeroSerieInconnu()).thenReturn(false);
    when(o2.getNumeroSerie()).thenReturn("SER456");
    when(vol.getObjetsVoles()).thenReturn(List.of(o1, o2));

    List<ObjectItem> result = mapper.buildObjectsFromIncident(vol);

    assertEquals(2, result.size());
    assertEquals(Ech051Constants.OBJECT_KEY_TIERS, result.get(0).getKey());
    assertEquals("51", result.get(1).getKey());
  }

  @Test
  void shouldAssignDistinctXmlKeysForMultipleVehiclesFromVol() {
    Vol vol = mock(Vol.class);
    ObjetIncident v1 = mockVehicleObjet();
    ObjetIncident v2 = mockVehicleObjet();
    when(vol.getObjetsVoles()).thenReturn(List.of(v1, v2));

    List<VehicleItem> result = mapper.buildVehiclesFromIncident(vol);

    assertEquals(2, result.size());
    assertEquals(Ech051Constants.VEHICLE_KEY, result.get(0).getKey());
    assertEquals("61", result.get(1).getKey());
  }

  @Test
  void shouldBuildVehiclesFromVolForVehicleObjects() {
    Vol vol = mock(Vol.class);
    ObjetIncident vehicle = mockVehicleObjet();
    when(vol.getObjetsVoles()).thenReturn(List.of(vehicle));

    List<VehicleItem> result = mapper.buildVehiclesFromIncident(vol);

    assertEquals(1, result.size());
    VehicleItem item = result.get(0);
    assertEquals(Ech051Constants.VEHICLE_KEY, item.getKey());
    assertEquals("VIN123", item.getVin());
    assertEquals("CADRE123", item.getFrameNumber());
    assertEquals("VELO123", item.getVelofinderId());
    assertNotNull(item.getTypeOfVehicle());
    assertNotNull(item.getMark());
    assertNotNull(item.getModelType());
    assertNotNull(item.getColour());
    assertNotNull(item.getColourSecondary());
    assertNotNull(item.getNumberPlate());
    assertEquals("GE123456", item.getNumberPlate().getNumber());
    assertEquals("CH", item.getNumberPlate().getCountry().getCode());
    assertEquals("GE", item.getNumberPlate().getCanton().getCode());
  }

  @Test
  void shouldMapVehicleInsuranceFields() {
    ObjetIncident vehicle = mockVehicleObjet();
    when(vehicle.getNumeroAssurance()).thenReturn("3213213");
    when(vehicle.getNumeroVignette()).thenReturn("432432432");
    when(vehicle.getNumeroMaster()).thenReturn("432432432");
    Vol vol = mock(Vol.class);
    when(vol.getObjetsVoles()).thenReturn(List.of(vehicle));

    VehicleItem item = mapper.buildVehiclesFromIncident(vol).getFirst();

    assertEquals("3213213", item.getInsuranceNumber());
    assertEquals("432432432", item.getVignetteNumber());
    assertEquals("432432432", item.getMasterNumber());
  }

  @Test
  void shouldExcludeNonVehicleObjectWithoutIdentificationFromMyAbiForVol() {
    ObjetIncident laptop = objetSansIdentification();
    Vol vol = mockVolWith(laptop);

    assertTrue(mapper.buildObjectsFromIncident(vol).isEmpty());
    assertTrue(mapper.buildVehiclesFromIncident(vol).isEmpty());
  }

  @Test
  void shouldExcludeNonVehicleObjectWithoutIdentificationFromMyAbiForDommage() {
    ObjetIncident laptop = objetSansIdentification();
    DommageMateriel dommage = mock(DommageMateriel.class);
    when(dommage.getObjetDegrades()).thenReturn(List.of(laptop));

    assertTrue(mapper.buildObjectsFromIncident(dommage).isEmpty());
    assertTrue(mapper.buildVehiclesFromIncident(dommage).isEmpty());
  }

  @Test
  void shouldNotUseDommageFallbackWhenDegradedObjectsExistButLackIdentification() {
    DommageMateriel dommage = mock(DommageMateriel.class);
    when(dommage.getObjetDegrades()).thenReturn(List.of(objetSansIdentification()));

    assertTrue(mapper.buildObjectsFromIncident(dommage).isEmpty());
  }

  private static ObjetIncident objetSansIdentification() {
    return ObjetIncident.builder()
        .categorieObjet("objet")
        .type(new RipolCode("713103", "Ordinateur portable"))
        .fabricant(new RipolCode("4865", "Apple"))
        .modele(new RipolCode("224124", "MacBook Pro"))
        .numeroSerieInconnu(true)
        .numeroIMEIInconnu(true)
        .build();
  }

  @Test
  void shouldBuildPlateTheftAsObjectAndNotVehicle() {
    ObjetIncident plaque = ObjetIncident.builder()
        .categorieObjet("plaque")
        .plaqueNumero("GE123456")
        .build();
    Vol vol = mockVolWith(plaque);

    List<ObjectItem> objects = mapper.buildObjectsFromIncident(vol);
    List<VehicleItem> vehicles = mapper.buildVehiclesFromIncident(vol);

    assertEquals(1, objects.size());
    assertTrue(vehicles.isEmpty());
    assertTrue(objects.get(0).getAdditionalInformation().contains("Autre indications; Numéro de plaque: GE123456"));
  }

  @Test
  void shouldBuildIdentityDocumentCodeAsObjectAndNotVehicle() {
    ObjetIncident passeport = ObjetIncident.builder()
        .categorieObjet("documents")
        .sousCategorie("papiers_identite")
        .type(new RipolCode("200300", "Passeport"))
        .build();
    Vol vol = mockVolWith(passeport);

    List<ObjectItem> objects = mapper.buildObjectsFromIncident(vol);
    List<VehicleItem> vehicles = mapper.buildVehiclesFromIncident(vol);

    assertEquals(1, objects.size());
    assertTrue(vehicles.isEmpty());
    assertEquals("200300", objects.getFirst().getTypeOfObject().getCode());
  }

  @Test
  void shouldOnlyMapIdentifiableDocumentsToMyAbi() {
    ObjetIncident carteIdentite = document("200100", "Carte d'identité");
    ObjetIncident passeport = document("200300", "Passeport");
    ObjetIncident permisTravail = document("200501", "Permis de travail");
    ObjetIncident carteBancaire = document("265100", "Carte bancaire");
    carteBancaire.setNumeroSerie("NUM-CARTE");
    ObjetIncident carteAssurance = document("250100", "Carte d'assurance maladie");
    ObjetIncident permisConduire = document("200500", "Permis de conduire");
    Vol vol = mock(Vol.class);
    when(vol.getObjetsVoles()).thenReturn(List.of(
        carteIdentite, passeport, permisTravail, carteBancaire, carteAssurance, permisConduire));

    List<ObjectItem> objects = mapper.buildObjectsFromIncident(vol);

    assertEquals(List.of("200100", "200300", "200501"),
        objects.stream().map(item -> item.getTypeOfObject().getCode()).toList());
  }

  @Test
  void shouldOnlyMapElectronicDevicesWithImeiAndJewelryWithSerial() {
    ObjetIncident telephone = identified("telephone", "713103", "Téléphone mobile", "356938035643809", null);
    ObjetIncident telephoneSansImei = identified("telephone", "713103", "Téléphone mobile", null, "SER-TEL");
    ObjetIncident tablette = identified("informatique", "724100", "Tablette", "490154203237518", null);
    ObjetIncident montre = identified("bijoux", "320100", "Montre", null, "SER-MONTRE");
    ObjetIncident bagueSansSerie = identified("bijoux", "350100", "Bague", null, null);
    bagueSansSerie.setGravure("initiales");
    ObjetIncident ordinateur = identified("informatique", "722100", "Ordinateur portable", null, "SER-PC");
    ObjetIncident ordinateurSansSerie = identified("informatique", "722100", "Ordinateur portable", null, null);
    ObjetIncident telephoneFixe = identified("telephone", "713001", "Téléphone fixe", null, "SER-FIXE");
    ObjetIncident veste = identified("vetements", "030100", "Veste", null, "SER-VESTE");
    Vol vol = mock(Vol.class);
    when(vol.getObjetsVoles()).thenReturn(List.of(
        telephone, telephoneSansImei, tablette, montre, bagueSansSerie, ordinateur, ordinateurSansSerie, telephoneFixe, veste));

    List<ObjectItem> objects = mapper.buildObjectsFromIncident(vol);

    assertEquals(List.of("713103", "724100", "320100", "722100", "713001"),
        objects.stream().map(item -> item.getTypeOfObject().getCode()).toList());
  }

  private static ObjetIncident identified(String categorie, String code, String label, String imei, String serial) {
    return ObjetIncident.builder()
        .categorieObjet(categorie)
        .type(new RipolCode(code, label))
        .numeroIMEI(imei)
        .numeroSerie(serial)
        .build();
  }

  private static ObjetIncident document(String code, String label) {
    return ObjetIncident.builder()
        .categorieObjet("documents")
        .type(new RipolCode(code, label))
        .build();
  }

  @Test
  void shouldBuildObjectsFromDommageWhenNonVehicleObjectsExist() {
    DommageMateriel dommage = mock(DommageMateriel.class);
    ObjetIncident object = mockObjet(false);
    when(dommage.getObjetDegrades()).thenReturn(List.of(object));

    List<ObjectItem> result = mapper.buildObjectsFromIncident(dommage);

    assertEquals(1, result.size());
    assertNotNull(result.get(0).getIdentification());
  }

  @Test
  void shouldNotBuildObjectFromDommageWhenNoDegradedObjectExists() {
    DommageMateriel dommage = mock(DommageMateriel.class);
    when(dommage.getObjetDegrades()).thenReturn(List.of());

    assertTrue(mapper.buildObjectsFromIncident(dommage).isEmpty());

    when(dommage.getObjetDegrades()).thenReturn(null);
    assertTrue(mapper.buildObjectsFromIncident(dommage).isEmpty());
  }

  @Test
  void shouldBuildVehiclesFromDommage() {
    DommageMateriel dommage = mock(DommageMateriel.class);
    ObjetIncident vehicle = mockVehicleObjet();
    when(dommage.getObjetDegrades()).thenReturn(List.of(vehicle));

    List<VehicleItem> result = mapper.buildVehiclesFromIncident(dommage);

    assertEquals(1, result.size());
    assertEquals("VIN123", result.get(0).getVin());
    assertNotNull(result.get(0).getNumberPlate());
  }

  @Test
  void shouldReturnEmptyListsForUnsupportedIncidentOrNullCollections() {
    IncidentBase incident = mock(IncidentBase.class);

    assertTrue(mapper.buildObjectsFromIncident(incident).isEmpty());
    assertTrue(mapper.buildVehiclesFromIncident(incident).isEmpty());

    Vol vol = mock(Vol.class);
    when(vol.getObjetsVoles()).thenReturn(null);
    assertTrue(mapper.buildObjectsFromIncident(vol).isEmpty());
    assertTrue(mapper.buildVehiclesFromIncident(vol).isEmpty());

    DommageMateriel dommage = mock(DommageMateriel.class);
    when(dommage.getObjetDegrades()).thenReturn(null);
    assertTrue(mapper.buildVehiclesFromIncident(dommage).isEmpty());
  }

  @Test
  void shouldBuildAllRipolReferences() {
    ObjetIncident objet = mockObjet(false);

    RipolReference objectType = mapper.buildObjectTypeReference(objet);
    RipolReference brand = mapper.buildBrandReference(objet);
    RipolReference model = mapper.buildModelReference(objet);
    RipolReference colour = mapper.buildColourReference(objet);
    RipolReference colour2 = mapper.buildColourSecondaireReference(objet);
    RipolReference vehicleType = mapper.buildVehicleTypeReference(objet);
    RipolReference vehicleBrand = mapper.buildBrandReference(objet);
    RipolReference vehicleModel = mapper.buildModelReference(objet);
    RipolReference vehicleColour = mapper.buildVehicleColourReference(objet);
    RipolReference vehicleColour2 = mapper.buildVehicleColourSecondaireReference(objet);

    assertEquals("TYPE1", objectType.getCode());
    assertEquals(TYPE_OBJET, objectType.getSourceTable());

    assertEquals("FAB1", brand.getCode());
    assertEquals(OBJET_MARQUE, brand.getSourceTable());

    assertEquals("MOD1", model.getCode());
    assertEquals(OBJET_MODELE, model.getSourceTable());

    assertEquals("COL1", colour.getCode());
    assertEquals(OBJET_COULEUR, colour.getSourceTable());

    assertEquals("COL2", colour2.getCode());
    assertEquals(OBJET_COULEUR, colour2.getSourceTable());

    assertEquals("TYPE1", vehicleType.getCode());
    assertEquals(TYPE_VEHICULE, vehicleType.getSourceTable());

    assertEquals("FAB1", vehicleBrand.getCode());
    assertEquals(OBJET_MARQUE, vehicleBrand.getSourceTable());

    assertEquals("MOD1", vehicleModel.getCode());
    assertEquals(OBJET_MODELE, vehicleModel.getSourceTable());

    assertEquals("COL1", vehicleColour.getCode());
    assertEquals(COULEUR_VEHICULE, vehicleColour.getSourceTable());

    assertEquals("COL2", vehicleColour2.getCode());
    assertEquals(COULEUR_VEHICULE, vehicleColour2.getSourceTable());
  }

  @Test
  void shouldReturnNullForMissingRipolReferenceData() {
    ObjetIncident objet = mock(ObjetIncident.class);

    assertNull(mapper.buildObjectTypeReference(objet));
    assertNull(mapper.buildBrandReference(objet));
    assertNull(mapper.buildModelReference(objet));
    assertNull(mapper.buildColourReference(objet));
    assertNull(mapper.buildColourSecondaireReference(objet));
    assertNull(mapper.buildVehicleTypeReference(objet));
    assertNull(mapper.buildBrandReference(objet));
    assertNull(mapper.buildModelReference(objet));
    assertNull(mapper.buildVehicleColourReference(objet));
    assertNull(mapper.buildVehicleColourSecondaireReference(objet));
  }

  @Test
  void shouldBuildIdentificationFromImeiOrSerialNumber() {
    ObjetIncident imeiObject = mock(ObjetIncident.class);
    when(imeiObject.isNumeroIMEIInconnu()).thenReturn(false);
    when(imeiObject.getNumeroIMEI()).thenReturn("IMEI123");
    when(imeiObject.getNumeroSerie()).thenReturn("SER123");

    Identification identificationImei = mapper.buildIdentification(imeiObject);
    assertNotNull(identificationImei);
    assertEquals("IMEI", identificationImei.getType());
    assertEquals("IMEI123", identificationImei.getNumber());

    ObjetIncident serialObject = mock(ObjetIncident.class);
    when(serialObject.isNumeroSerieInconnu()).thenReturn(false);
    when(serialObject.getNumeroSerie()).thenReturn("SER999");

    Identification identificationSerial = mapper.buildIdentification(serialObject);
    assertNotNull(identificationSerial);
    assertEquals("serialNumber", identificationSerial.getType());
    assertEquals("SER999", identificationSerial.getNumber());

    ObjetIncident emptyObject = mock(ObjetIncident.class);
    assertNull(mapper.buildIdentification(emptyObject));
  }

  @Test
  void shouldBuildAdditionalInfo() {
    ObjetIncident objet = mock(ObjetIncident.class);
    when(objet.isNumeroCadreInconnu()).thenReturn(true);
    when(objet.isVinInconnu()).thenReturn(true);

    String result = mapper.buildObjectAdditionalInfo(objet);

    assertNotNull(result);
    assertTrue(result.startsWith("Autre indications; "));
    assertTrue(result.contains("Numéro de cadre inconnu: oui"));
    assertTrue(result.contains("Numéro de châssis (VIN) inconnu: oui"));
    assertFalse(result.contains("Numéro IMEI inconnu"));
    assertFalse(result.contains("Numéro de série inconnu"));
    assertEquals(result, mapper.buildVehicleAdditionalInfo(objet));
  }

  @Test
  void shouldOmitIdentificationFieldsFromMyAbiWhenAbsent() {
    ObjetIncident nonVehicle = ObjetIncident.builder()
        .categorieObjet("documents")
        .type(new RipolCode("TYPE1", "Passeport"))
        .numeroIMEIInconnu(true)
        .numeroSerieInconnu(true)
        .numeroSerie("SER123")
        .gravure("  ")
        .build();

    ObjetIncident vehicle = mock(ObjetIncident.class);
    when(vehicle.isVehicleType()).thenReturn(true);
    when(vehicle.isVinInconnu()).thenReturn(false);
    when(vehicle.getVin()).thenReturn("VIN123");
    when(vehicle.isPlaqueInconnu()).thenReturn(true);
    when(vehicle.getPlaqueNumero()).thenReturn("GE123456");
    when(vehicle.getTypeCode()).thenReturn("TYPE1");
    when(vehicle.getTypeLabel()).thenReturn("Type");

    Vol vol = mock(Vol.class);
    when(vol.getObjetsVoles()).thenReturn(List.of(nonVehicle, vehicle));

    ObjectItem objectItem = mapper.buildObjectsFromIncident(vol).getFirst();
    VehicleItem vehicleItem = mapper.buildVehiclesFromIncident(vol).getFirst();

    assertNull(objectItem.getNumeroSerie());
    assertNull(objectItem.getGravure());
    assertNull(objectItem.getIdentification());
    assertNull(vehicleItem.getNumberPlate());
  }

  @Test
  void shouldReturnNullAdditionalInfoWhenNothingToAdd() {
    ObjetIncident objet = mock(ObjetIncident.class);

    assertNull(mapper.buildObjectAdditionalInfo(objet));
    assertNull(mapper.buildVehicleAdditionalInfo(objet));
  }

  @Test
  void shouldBuildNumberPlateCountryAndCantonOnlyWhenPlateExists() {
    ObjetIncident objet = mock(ObjetIncident.class);
    when(objet.isVehicleType()).thenReturn(true);
    when(objet.getTypeCode()).thenReturn("TYPE1");
    when(objet.getTypeLabel()).thenReturn("Vélo");
    when(objet.getPlaqueNumero()).thenReturn("VD123456");
    when(objet.getPlaquePaysCode()).thenReturn("CH");
    when(objet.getPlaquePaysLabel()).thenReturn("Suisse");
    when(objet.getPlaqueCantonCode()).thenReturn("VD");
    when(objet.getPlaqueCantonLabel()).thenReturn("Vaud");

    List<VehicleItem> result = mapper.buildVehiclesFromIncident(mockVolWith(objet));

    assertEquals(1, result.size());
    assertNotNull(result.get(0).getNumberPlate());
    assertEquals("VD123456", result.get(0).getNumberPlate().getNumber());

    RipolLocation country = result.get(0).getNumberPlate().getCountry();
    assertNotNull(country);
    assertEquals("CH", country.getCode());
    assertEquals("Suisse", country.getLabel());
    assertEquals(PLAQUE_PAYS, country.getSourceTable());

    RipolLocation canton = result.get(0).getNumberPlate().getCanton();
    assertNotNull(canton);
    assertEquals("VD", canton.getCode());
    assertEquals("Vaud", canton.getLabel());
    assertEquals(PLAQUE_CANTON, canton.getSourceTable());
  }

  @Test
  void shouldBuildCyberObjectsWithVictimIdentityAndUndeliveredItem() {
    AchatNonRecu achat = new AchatNonRecu();
    achat.setMontantDelitAchatLigne("100");
    achat.setArticleNonLivreDescription("Article non livré");

    Cybercrime cybercrime = new Cybercrime();
    cybercrime.setTypeCybercrime(TypeCybercrime.ACHAT_NON_RECU);
    cybercrime.setAchatNonRecu(achat);

    InformationsPersonnelles infos = new InformationsPersonnelles();
    infos.setLienAvecPersonne(LienAvecPersonne.MOI_MEME);
    infos.setTypeDocumentIdentite(TypeDocumentIdentite.CARTE_IDENTITE);
    infos.setNumeroDocumentIdentite("ID-12345");
    infos.setTitreSejour(TitreSejour.PERMIS_B);

    List<ObjectItem> result = mapper.buildCyberObjects(cybercrime, infos);

    assertEquals(2, result.size());
    ObjectItem identity = result.getFirst();
    assertEquals(Ech051Constants.OBJECT_KEY_CYBER_VICTIM_IDENTITY, identity.getKey());
    assertEquals(Ech051Constants.OBJECT_TYPE_CYBER_IDENTITY_CODE, identity.getTypeOfObject().getCode());
    assertNotNull(identity.getOfficialDocument());
    assertEquals("02", identity.getOfficialDocument().getPermitCategory().getCode());
    assertEquals(PKS_AUFENTHALT, identity.getOfficialDocument().getPermitCategory().getSourceTable());
    assertEquals("IDPass", identity.getIdentification().getType());
    assertEquals("ID-12345", identity.getIdentification().getNumber());

    ObjectItem undelivered = result.get(1);
    assertEquals(Ech051Constants.OBJECT_KEY_CYBER_UNDELIVERED_ITEM, undelivered.getKey());
  }

  @Test
  void shouldBuildCyberObjectsWithTiersVictimIdentity() {
    AchatNonRecu achat = new AchatNonRecu();
    achat.setMontantDelitAchatLigne("50");

    Cybercrime cybercrime = new Cybercrime();
    cybercrime.setTypeCybercrime(TypeCybercrime.ACHAT_NON_RECU);
    cybercrime.setAchatNonRecu(achat);

    Tiers tiers = new Tiers();
    tiers.setTypeDocumentIdentite(TypeDocumentIdentite.PASSEPORT);
    tiers.setNumeroDocumentIdentite("P-99");

    InformationsPersonnelles infos = new InformationsPersonnelles();
    infos.setLienAvecPersonne(LienAvecPersonne.TIERS);
    infos.setTiers(tiers);

    List<ObjectItem> result = mapper.buildCyberObjects(cybercrime, infos);

    assertEquals(2, result.size());
    assertEquals("Passport", result.getFirst().getIdentification().getType());
    assertEquals("P-99", result.getFirst().getIdentification().getNumber());
    assertNull(result.getFirst().getOfficialDocument());
  }

  @Test
  void shouldBuildCyberObjectsWithEntrepriseDeclarantIdentity() {
    AchatNonRecu achat = new AchatNonRecu();
    achat.setMontantDelitAchatLigne("2342");

    Cybercrime cybercrime = new Cybercrime();
    cybercrime.setTypeCybercrime(TypeCybercrime.ACHAT_NON_RECU);
    cybercrime.setAchatNonRecu(achat);

    Organisation org = new Organisation();
    org.setNom("Demo SA");
    org.setEmail("contact@demo-sa.example.org");
    org.setTelephone("4122334455");
    org.setAdresse(new Adresse("Rue du Test 12", "", "1200", "Genève", "1200", "CH", "8100"));

    InformationsPersonnelles infos = new InformationsPersonnelles();
    infos.setLienAvecPersonne(LienAvecPersonne.ENTREPRISE);
    infos.setOrganisation(org);
    infos.setNom("Dupont");
    infos.setPrenom("Jean");
    infos.setTypeDocumentIdentite(TypeDocumentIdentite.CARTE_IDENTITE);
    infos.setNumeroDocumentIdentite("X9876543");
    infos.setTitreSejour(TitreSejour.PERMIS_B);

    List<ObjectItem> result = mapper.buildCyberObjects(cybercrime, infos);

    assertEquals(2, result.size());
    ObjectItem identity = result.getFirst();
    assertEquals(Ech051Constants.OBJECT_KEY_CYBER_VICTIM_IDENTITY, identity.getKey());
    assertEquals("IDPass", identity.getIdentification().getType());
    assertEquals("X9876543", identity.getIdentification().getNumber());
    assertNotNull(identity.getOfficialDocument());
    assertEquals("02", identity.getOfficialDocument().getPermitCategory().getCode());
  }

  @Test
  void shouldSkipCyberIdentityObjectWhenDocumentNumberMissing() {
    AchatNonRecu achat = new AchatNonRecu();
    achat.setMontantDelitAchatLigne("50");

    Cybercrime cybercrime = new Cybercrime();
    cybercrime.setTypeCybercrime(TypeCybercrime.ACHAT_NON_RECU);
    cybercrime.setAchatNonRecu(achat);

    InformationsPersonnelles infos = new InformationsPersonnelles();
    infos.setTypeDocumentIdentite(TypeDocumentIdentite.CARTE_IDENTITE);
    infos.setNumeroDocumentIdentite("");

    List<ObjectItem> result = mapper.buildCyberObjects(cybercrime, infos);

    assertEquals(1, result.size());
    assertEquals(Ech051Constants.OBJECT_KEY_CYBER_UNDELIVERED_ITEM, result.getFirst().getKey());
  }

  @Test
  void shouldReturnNullNumberPlateWhenPlateNumberMissing() {
    ObjetIncident objet = mock(ObjetIncident.class);
    when(objet.isVehicleType()).thenReturn(true);
    when(objet.isVinInconnu()).thenReturn(false);
    when(objet.getVin()).thenReturn("VIN123");
    when(objet.getTypeCode()).thenReturn("TYPE1");
    when(objet.getTypeLabel()).thenReturn("Vélo");
    when(objet.getPlaqueNumero()).thenReturn(" ");

    List<VehicleItem> result = mapper.buildVehiclesFromIncident(mockVolWith(objet));

    assertEquals(1, result.size());
    assertNull(result.get(0).getNumberPlate());
  }

  private static Vol mockVolWith(ObjetIncident objet) {
    Vol vol = mock(Vol.class);
    when(vol.getObjetsVoles()).thenReturn(List.of(objet));
    return vol;
  }

  private static ObjetIncident mockObjet(boolean vehicleType) {
    ObjetIncident objet = mock(ObjetIncident.class);
    when(objet.isVehicleType()).thenReturn(vehicleType);
    when(objet.isIdentifiedObject()).thenReturn(!vehicleType);
    when(objet.getTypeCode()).thenReturn("TYPE1");
    when(objet.getTypeLabel()).thenReturn("Type label");
    when(objet.getFabricantCode()).thenReturn("FAB1");
    when(objet.getFabricantLabel()).thenReturn("Apple");
    when(objet.getFabricantAutre()).thenReturn("Autre fabricant");
    when(objet.getModeleCode()).thenReturn("MOD1");
    when(objet.getModeleLabel()).thenReturn("MacBook");
    when(objet.getModeleAutre()).thenReturn("Autre modèle");
    when(objet.getCouleurCode()).thenReturn("COL1");
    when(objet.getCouleurLabel()).thenReturn("Noir");
    when(objet.getCouleurSecondaireCode()).thenReturn("COL2");
    when(objet.getCouleurSecondaireLabel()).thenReturn("Gris");
    when(objet.getRealValue()).thenReturn("1500");
    when(objet.getPurchaseDate()).thenReturn("2024-01-01");
    when(objet.getNumeroSerie()).thenReturn("SER123");
    when(objet.getGravure()).thenReturn("GRAV123");
    when(objet.getNumeroIMEI()).thenReturn("IMEI123");
    when(objet.isNumeroIMEIInconnu()).thenReturn(false);
    when(objet.isNumeroSerieInconnu()).thenReturn(false);
    when(objet.isNumeroCadreInconnu()).thenReturn(true);
    when(objet.isVinInconnu()).thenReturn(true);
    when(objet.isPlaqueInconnu()).thenReturn(true);
    return objet;
  }

  private static ObjetIncident mockVehicleObjet() {
    ObjetIncident objet = mockObjet(true);
    when(objet.getVin()).thenReturn("VIN123");
    when(objet.getNumeroCadre()).thenReturn("CADRE123");
    when(objet.getVelofinderId()).thenReturn("VELO123");
    when(objet.getPlaqueNumero()).thenReturn("GE123456");
    when(objet.isPlaqueInconnu()).thenReturn(false);
    when(objet.getPlaquePaysCode()).thenReturn("CH");
    when(objet.getPlaquePaysLabel()).thenReturn("Suisse");
    when(objet.getPlaqueCantonCode()).thenReturn("GE");
    when(objet.getPlaqueCantonLabel()).thenReturn("Genève");
    return objet;
  }
}
