package apijeurole.combat.application;

import apijeurole.commun.domain.ErreurMetier;
import apijeurole.commun.domain.LanceurDes;
import apijeurole.commun.infrastructure.DesAleatoires;
import apijeurole.heros.application.HerosService;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.infrastructure.InMemoryCatalogueEquipement;
import apijeurole.heros.infrastructure.InMemoryHerosRepository;
import apijeurole.partie.domain.MembreGroupe;
import apijeurole.partie.domain.Partie;
import apijeurole.partie.infrastructure.InMemoryPartieRepository;
import apijeurole.partie.infrastructure.PartiePersistenceMapper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PartieDeTest {

    static class DeTruque implements LanceurDes {
        private final Deque<Integer> resultats = new ArrayDeque<>();

        void prevoir(int... valeurs) {
            for (int valeur : valeurs) {
                resultats.add(valeur);
            }
        }

        @Override
        public int lancer(int nbDes, int nbFaces) {
            return resultats.removeFirst();
        }
    }

    final DeTruque de = new DeTruque();
    final InMemoryHerosRepository herosRepository = new InMemoryHerosRepository();
    final InMemoryPartieRepository parties = new InMemoryPartieRepository(new PartiePersistenceMapper());
    final InMemoryCatalogueEquipement catalogue = new InMemoryCatalogueEquipement();
    private final HerosService herosService = new HerosService(herosRepository, catalogue, new DesAleatoires());

    Heros creerHeros(UUID joueurId, String nom, String espece, String classe) {
        UUID id = herosService.creerHeros(joueurId, nom, espece, classe, scores()).id();
        return herosRepository.trouverParId(id).orElseThrow();
    }

    Partie lancerPartie(Heros... heros) {
        List<MembreGroupe> groupe = new ArrayList<>();
        for (Heros h : heros) {
            groupe.add(new MembreGroupe(h.getProprietaireId(), h.getId()));
        }
        Partie partie = new Partie(UUID.randomUUID(), UUID.randomUUID(), groupe);
        parties.save(partie);
        return partie;
    }

    Partie partie(Partie partie) {
        return parties.fetchById(partie.getId());
    }

    static ErreurMetier erreur(Runnable action) {
        return assertThrows(ErreurMetier.class, action::run);
    }

    private static Map<TypeCaracteristique, Integer> scores() {
        Map<TypeCaracteristique, Integer> valeurs = new EnumMap<>(TypeCaracteristique.class);
        valeurs.put(TypeCaracteristique.FORCE, 15);
        valeurs.put(TypeCaracteristique.DEXTERITE, 12);
        valeurs.put(TypeCaracteristique.CONSTITUTION, 14);
        valeurs.put(TypeCaracteristique.INTELLIGENCE, 10);
        valeurs.put(TypeCaracteristique.SAGESSE, 10);
        valeurs.put(TypeCaracteristique.CHARISME, 10);
        return valeurs;
    }
}
