package apijeurole.heros.domain.classe;

import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.equipement.IdsEquipement;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/** Classes jouables : Guerrier et Rôdeur (le client a retiré le Mage et le Clerc de cette version). */
public enum ClasseHeros {

    GUERRIER("Guerrier", "WARRIOR", 12,
            IdsEquipement.EPEE_LONGUE, IdsEquipement.ARMURE_DE_MAILLES,
            Set.of(IdsEquipement.EPEE_LONGUE, IdsEquipement.HACHE, IdsEquipement.MASSE, IdsEquipement.DAGUE,
                    IdsEquipement.BATON, IdsEquipement.ARMURE_DE_CUIR, IdsEquipement.ARMURE_DE_MAILLES)),

    RODEUR("Rôdeur", "RANGER", 10,
            IdsEquipement.ARC, IdsEquipement.ARMURE_DE_CUIR,
            Set.of(IdsEquipement.ARC, IdsEquipement.DAGUE, IdsEquipement.EPEE_LONGUE,
                    IdsEquipement.ARMURE_DE_CUIR));

    private final String nom;
    private final String code;
    private final int pvDeBase;
    private final String armeDeDepartId;
    private final String armureDeDepartId;
    private final Set<String> equipementsPermis;

    ClasseHeros(String nom, String code, int pvDeBase, String armeDeDepartId, String armureDeDepartId,
                Set<String> equipementsPermis) {
        this.nom = nom;
        this.code = code;
        this.pvDeBase = pvDeBase;
        this.armeDeDepartId = armeDeDepartId;
        this.armureDeDepartId = armureDeDepartId;
        this.equipementsPermis = equipementsPermis;
    }

    public String getNom() {
        return nom;
    }

    /** Code utilisé dans l'API : WARRIOR, RANGER. */
    public String code() {
        return code;
    }

    public int getPvDeBase() {
        return pvDeBase;
    }

    public String armeDeDepartId() {
        return armeDeDepartId;
    }

    public String armureDeDepartId() {
        return armureDeDepartId;
    }

    /** Armes et armures que la classe peut équiper (selon le tableau de la story H7). */
    public boolean peutUtiliser(Equipement equipement) {
        return equipementsPermis.contains(equipement.id());
    }

    /** @return la classe portant ce code, ou vide si le code est inconnu */
    public static Optional<ClasseHeros> depuisCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        String recherche = code.trim().toUpperCase(Locale.ROOT);
        return Arrays.stream(values()).filter(c -> c.code.equals(recherche)).findFirst();
    }
}