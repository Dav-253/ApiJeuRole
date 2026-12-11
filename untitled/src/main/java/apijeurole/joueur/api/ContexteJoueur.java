package apijeurole.joueur.api;

import jakarta.ws.rs.core.SecurityContext;

import java.security.Principal;
import java.util.UUID;

final class ContexteJoueur implements SecurityContext {

    private static final String SCHEMA = "Bearer";

    private final UUID joueurId;

    ContexteJoueur(UUID joueurId) {
        this.joueurId = joueurId;
    }

    @Override
    public Principal getUserPrincipal() {
        return joueurId::toString;
    }

    @Override
    public boolean isUserInRole(String role) {
        return false;
    }

    @Override
    public boolean isSecure() {
        return false;
    }

    @Override
    public String getAuthenticationScheme() {
        return SCHEMA;
    }
}
