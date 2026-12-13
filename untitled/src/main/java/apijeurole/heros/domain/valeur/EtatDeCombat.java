package apijeurole.heros.domain.valeur;

public class EtatDeCombat {

    private boolean aFui;
    private boolean enGarde;

    public boolean aFui() {
        return aFui;
    }

    public boolean enGarde() {
        return enGarde;
    }

    public void fuir() {
        aFui = true;
        enGarde = false;
    }

    public void leverLaGarde() {
        enGarde = true;
    }

    public void baisserLaGarde() {
        enGarde = false;
    }

    public void reinitialiser() {
        aFui = false;
        enGarde = false;
    }
}
