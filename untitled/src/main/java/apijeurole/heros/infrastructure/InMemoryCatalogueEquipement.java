package apijeurole.heros.infrastructure;

import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.Armure;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.heros.domain.equipement.CategorieArmure;
import apijeurole.heros.domain.equipement.De;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.equipement.IdsEquipement;
import apijeurole.heros.domain.equipement.PotionSoin;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Catalogue rempli au démarrage : six armes, deux armures, une potion. Aucune route ne le modifie. */
public class InMemoryCatalogueEquipement implements CatalogueEquipement {

    private final Map<String, Equipement> parId = new LinkedHashMap<>();

    public InMemoryCatalogueEquipement() {
        this(equipementDeBase());
    }

    public InMemoryCatalogueEquipement(List<Equipement> equipements) {
        equipements.forEach(e -> parId.put(e.id(), e));
    }

    public static List<Equipement> equipementDeBase() {
        return List.of(
                new Arme(IdsEquipement.EPEE_LONGUE, "Épée longue", new De(1, 8), TypeCaracteristique.FORCE),
                new Arme(IdsEquipement.HACHE, "Hache", new De(1, 10), TypeCaracteristique.FORCE),
                new Arme(IdsEquipement.MASSE, "Masse", new De(1, 6), TypeCaracteristique.FORCE),
                new Arme(IdsEquipement.DAGUE, "Dague", new De(1, 4), TypeCaracteristique.DEXTERITE),
                new Arme(IdsEquipement.ARC, "Arc", new De(1, 8), TypeCaracteristique.DEXTERITE),
                new Arme(IdsEquipement.BATON, "Bâton", new De(1, 6), TypeCaracteristique.FORCE),
                new Armure(IdsEquipement.ARMURE_DE_CUIR, "Armure de cuir", CategorieArmure.LIGHT, 11, TypeCaracteristique.DEXTERITE),
                new Armure(IdsEquipement.ARMURE_DE_MAILLES, "Armure de mailles", CategorieArmure.HEAVY, 16, null),
                new PotionSoin(IdsEquipement.POTION_DE_SOIN, "Potion de soin", new De(2, 4), 2));
    }

    @Override
    public List<Equipement> tous() {
        return List.copyOf(parId.values());
    }

    @Override
    public Optional<Equipement> trouver(String id) {
        return Optional.ofNullable(id == null ? null : parId.get(id));
    }
}