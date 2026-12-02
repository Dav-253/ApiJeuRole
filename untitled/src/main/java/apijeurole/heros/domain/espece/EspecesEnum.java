package apijeurole.heros.domain.espece;

import apijeurole.heros.domain.caracteristique.TypeCaracteristique;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public enum EspecesEnum implements Espece {

    HUMAIN("Humain", "HUMAN", Map.of(
            TypeCaracteristique.FORCE, 1,
            TypeCaracteristique.DEXTERITE, 1,
            TypeCaracteristique.CONSTITUTION, 1,
            TypeCaracteristique.INTELLIGENCE, 1,
            TypeCaracteristique.SAGESSE, 1,
            TypeCaracteristique.CHARISME, 1
    )),

    ELFE("Elfe", "ELF", Map.of(
            TypeCaracteristique.DEXTERITE, 2,
            TypeCaracteristique.INTELLIGENCE, 1
    )),

    NAIN("Nain", "DWARF", Map.of(
            TypeCaracteristique.CONSTITUTION, 2,
            TypeCaracteristique.FORCE, 1
    )),

    ORC("Orc", "ORC", Map.of(
            TypeCaracteristique.FORCE, 2,
            TypeCaracteristique.CONSTITUTION, 1,
            TypeCaracteristique.INTELLIGENCE, -1
    ));

    private final String nom;
    private final String code;
    private final Map<TypeCaracteristique, Integer> modificateurs;

    EspecesEnum(String nom, String code, Map<TypeCaracteristique, Integer> modificateurs) {
        this.nom = nom;
        this.code = code;
        this.modificateurs = new EnumMap<>(TypeCaracteristique.class);
        this.modificateurs.putAll(modificateurs);
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public String code() {
        return code;
    }

    /** @return l'espèce portant ce code, ou vide si le code est inconnu */
    public static Optional<EspecesEnum> depuisCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        String recherche = code.trim().toUpperCase(Locale.ROOT);
        return Arrays.stream(values()).filter(e -> e.code.equals(recherche)).findFirst();
    }

    @Override
    public Map<TypeCaracteristique, Integer> getModificateursEspece() {
        return Collections.unmodifiableMap(modificateurs);
    }

}