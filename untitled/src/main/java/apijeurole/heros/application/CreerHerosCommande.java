package apijeurole.heros.application;

public record CreerHerosCommande(
        String nom,
        String espece,
        String classe,
        int force,
        int dexterite,
        int constitution,
        int intelligence,
        int sagesse,
        int charisme) {}
