package apijeurole.heros.api.dto;

public class CreerHerosRequest {
    public String name;

    public String species;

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
