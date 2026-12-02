package apijeurole.heros.domain.equipement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeTest {

    @Test
    void un_de_s_affiche_au_format_NdF() {
        assertEquals("1d8", new De(1, 8).toString());
    }

    @Test
    void doubler_double_le_nombre_de_des_pas_les_faces() {
        assertEquals(new De(2, 8), new De(1, 8).doubler());
    }

    @Test
    void un_de_invalide_est_refuse() {
        assertThrows(IllegalArgumentException.class, () -> new De(0, 6));
        assertThrows(IllegalArgumentException.class, () -> new De(1, 0));
    }

    @Test
    void le_lancer_passe_par_le_lanceur_injecte() {
        assertEquals(5, new De(2, 6).lancer((nombre, faces) -> nombre + faces - 3));
    }
}