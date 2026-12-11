package apijeurole.joueur.api.dto;

import apijeurole.joueur.application.JoueurVue;

public record JoueurResponse(String id, String pseudonym, String email) {
    public static JoueurResponse de(JoueurVue joueur) {
        return new JoueurResponse(joueur.id().toString(), joueur.pseudonyme(), joueur.courriel());
    }
}
