package apijeurole.heros.domain.valeur;

public class EtatDeCombat {

    private boolean aFui;

    public boolean aFui() {
        return aFui;
    }

    public void fuir() {
        aFui = true;
    }

    public void reinitialiser() {
        aFui = false;
    }
}
