package apijeurole.heros.domain.equipement;

import apijeurole.heros.domain.exception.InventairePleinException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** L'inventaire d'un héros : au plus 10 objets, une entrée par exemplaire (l'équipement porté compte). */
public class Inventaire {

    public static final int CAPACITE_MAX = 10;

    private final List<Equipement> objets = new ArrayList<>();

    public void ajouter(Equipement equipement) {
        Objects.requireNonNull(equipement, "L'équipement est obligatoire.");
        if (estPlein()) {
            throw new InventairePleinException();
        }
        objets.add(equipement);
    }

    public boolean contient(String equipementId) {
        return objets.stream().anyMatch(e -> e.id().equals(equipementId));
    }

    /** Retire un seul exemplaire. @return true si un exemplaire a été retiré. */
    public boolean retirerUnExemplaire(String equipementId) {
        for (int i = 0; i < objets.size(); i++) {
            if (objets.get(i).id().equals(equipementId)) {
                objets.remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean estPlein() {
        return objets.size() >= CAPACITE_MAX;
    }

    public int taille() {
        return objets.size();
    }

    /** Copie des objets, dans l'ordre d'ajout. */
    public List<Equipement> objets() {
        return List.copyOf(objets);
    }
}