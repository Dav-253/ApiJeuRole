package apijeurole.heros.api;

/** Corps JSON de POST /heroes (champs publics pour la liaison JSON-B). */
public class CreerHerosRequest {
    public String name;
    /** HUMAN, ELF, DWARF ou ORC. */
    public String species;
    /** WARRIOR ou RANGER. */
    public String heroClass;
    public AbilitiesRequest abilities;

    public static class AbilitiesRequest {
        public Integer strength;
        public Integer dexterity;
        public Integer constitution;
        public Integer intelligence;
        public Integer wisdom;
        public Integer charisma;
    }
}