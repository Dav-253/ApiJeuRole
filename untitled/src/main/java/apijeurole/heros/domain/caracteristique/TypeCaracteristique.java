package apijeurole.heros.domain.caracteristique;

public enum TypeCaracteristique {
    FORCE("Force", "STRENGTH"),
    DEXTERITE("Dextérité", "DEXTERITY"),
    CONSTITUTION("Constitution", "CONSTITUTION"),
    INTELLIGENCE("Intelligence", "INTELLIGENCE"),
    SAGESSE("Sagesse", "WISDOM"),
    CHARISME("Charisme", "CHARISMA");

    private final String caracteristique;
    private final String code;

    TypeCaracteristique(String caracteristique, String code) {
        this.caracteristique = caracteristique;
        this.code = code;
    }

    public String getCaracteristique() { return caracteristique; }

    /** Code utilisé dans l'API (STRENGTH, DEXTERITY, ...). */
    public String code() { return code; }
}