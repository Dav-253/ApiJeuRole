package apijeurole.partie.domain;

public enum EtatPartie {
    /** La partie est lancée : les héros peuvent s'attaquer. */
    EN_COURS,
    /** Il ne reste qu'un héros debout : plus aucune attaque n'est possible. */
    TERMINEE
}
