package apijeurole.combat.domain;

/** Le résultat d'un jet d'attaque ; {@code degats} vaut 0 quand l'attaque est ratée. */
public record ResultatAttaque(int jet, int totalAttaque, int classeArmureCible, IssueAttaque issue, int degats) {}