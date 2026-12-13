package apijeurole.heros.domain.valeur;

public class EtatDeCombat {

    private boolean aFui;
    private boolean enGarde;
    private boolean tirPrecisUtilise;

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

    public boolean tirPrecisUtilise() {
        return tirPrecisUtilise;
    }

    public void utiliserTirPrecis() {
        tirPrecisUtilise = true;
    }

    public void reinitialiser() {
        aFui = false;
        enGarde = false;
        tirPrecisUtilise = false;
    }
}
