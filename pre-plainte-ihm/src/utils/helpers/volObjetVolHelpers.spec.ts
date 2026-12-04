import { describe, expect, it } from "vitest";
import {
  afficheChampNumeroSerie,
  afficheChampsCouleur,
  hasVehiculeVoleAvecPlaque,
  validerPlaqueVehicule,
} from "@/utils/helpers/volObjetVolHelpers";
import {
  donneesPlaqueValides,
  reglesVolHelpers,
} from "@/test/business-rules/vol-helper.rules";

const t = (key: string) => key;

describe("regles metier des helpers vol et plaque", () => {
  reglesVolHelpers.forEach(regle => {
    regle.examples?.forEach(example => {
      it(`${regle.champDemande} - ${example.label}`, () => {
        const data = {
          ...donneesPlaqueValides,
          ...example.data,
        };

        if (regle.champDemande === "Plaque de vehicule") {
          const errors: Record<string, string> = {};
          const result = validerPlaqueVehicule(
            data,
            (field, message) => {
              errors[field] = message;
            },
            t,
          );

          expect(result).toBe(example.valid);

          if (!example.valid) {
            expect(errors[example.errorPath?.[0] ?? ""]).toBe(example.errorMessage);
          }
          return;
        }

        expect(hasVehiculeVoleAvecPlaque({
          ...data,
          objetsVolesValides: data.objetsVolesValides as any[] | undefined,
        } as any)).toBe(example.valid);
      });
    });
  });
});

describe("champ numero de serie", () => {
  it("s'affiche pour un telephone mobile, une tablette, un bijou et une piece d'identite", () => {
    expect(afficheChampNumeroSerie("telephone", { code: "713103", label: "Téléphone mobile" })).toBe(true);
    expect(afficheChampNumeroSerie("informatique", { code: "724100", label: "Tablette" })).toBe(true);
    expect(afficheChampNumeroSerie("bijoux", { code: "320100", label: "Montre" })).toBe(true);
    expect(afficheChampNumeroSerie("documents", { code: "200300", label: "Passeport" })).toBe(true);
    expect(afficheChampNumeroSerie("documents", { code: "200100", label: "Carte d'identité" })).toBe(true);
    expect(afficheChampNumeroSerie("documents", { code: "200501", label: "Permis de travail" })).toBe(true);
    expect(afficheChampNumeroSerie("telephone", { code: "713001", label: "Téléphone fixe" })).toBe(true);
    expect(afficheChampNumeroSerie("informatique", { code: "722100", label: "Ordinateur portable" })).toBe(true);
    expect(afficheChampNumeroSerie("informatique", { code: "721100", label: "Ordinateur fixe" })).toBe(true);
  });

  it("masque la couleur pour un document et la demande pour les autres objets", () => {
    expect(afficheChampsCouleur("documents")).toBe(false);
    expect(afficheChampsCouleur("vetements")).toBe(true);
    expect(afficheChampsCouleur("vehicule")).toBe(true);
    expect(afficheChampsCouleur("")).toBe(true);
  });

  it("reste masque pour un vetement, un permis de conduire ou un accessoire", () => {
    expect(afficheChampNumeroSerie("vetements", { code: "030100", label: "Veste" })).toBe(false);
    expect(afficheChampNumeroSerie("documents", { code: "200500", label: "Permis de conduire" })).toBe(false);
    expect(afficheChampNumeroSerie("telephone", { code: "714100", label: "Accessoire" })).toBe(false);
  });
});
