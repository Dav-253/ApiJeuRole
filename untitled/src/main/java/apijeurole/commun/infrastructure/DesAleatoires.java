package apijeurole.commun.infrastructure;

import apijeurole.commun.domain.Des;
import apijeurole.commun.domain.LanceurDes;

public class DesAleatoires implements LanceurDes {
    @Override
    public int lancer(int nbDes, int nbFaces) {
        return Des.lancer(nbDes, nbFaces);
    }
}
