package apijeurole.partie.domain;

import apijeurole.partie.domain.exception.GroupeInvalideException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PartieGroupeTest {

    private static List<MembreGroupe> membres(int n) {
        List<MembreGroupe> liste = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            liste.add(new MembreGroupe(UUID.randomUUID(), UUID.randomUUID()));
        }
        return liste;
    }

    @Test
    void une_partie_compte_de_2_a_4_heros() {
        for (int n = 2; n <= 4; n++) {
            assertEquals(n, new Partie(UUID.randomUUID(), UUID.randomUUID(), membres(n)).getGroupe().size());
        }
    }

    @Test
    void un_seul_heros_ou_plus_de_4_est_refuse() {
        assertThrows(GroupeInvalideException.class, () -> new Partie(UUID.randomUUID(), UUID.randomUUID(), membres(1)));
        assertThrows(GroupeInvalideException.class, () -> new Partie(UUID.randomUUID(), UUID.randomUUID(), membres(5)));
        assertThrows(GroupeInvalideException.class, () -> new Partie(UUID.randomUUID(), UUID.randomUUID(), List.of()));
    }
}
