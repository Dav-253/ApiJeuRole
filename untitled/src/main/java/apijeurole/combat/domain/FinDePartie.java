package apijeurole.combat.domain;

import apijeurole.heros.domain.Heros;

import java.util.List;
import java.util.Optional;

public final class FinDePartie {

    private FinDePartie() {}

    public static Optional<Heros> vainqueurUnique(List<Heros> heros) {
        List<Heros> debout = heros.stream().filter(h -> !h.estHorsCombat()).toList();
        return debout.size() == 1 ? Optional.of(debout.get(0)) : Optional.empty();
    }
}
