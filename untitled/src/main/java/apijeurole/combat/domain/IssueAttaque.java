package apijeurole.combat.domain;

public enum IssueAttaque {
    HIT,
    MISS,
    CRITICAL_HIT,
    CRITICAL_MISS;

    public boolean touche() {
        return this == HIT || this == CRITICAL_HIT;
    }
}
