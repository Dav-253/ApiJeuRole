package apijeurole.heros.application;

import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosFactory;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.classe.ClasseHeros;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.heros.domain.espece.EspecesEnum;
import apijeurole.commun.domain.RequeteInvalideException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class HerosService {

    private final HerosRepository herosRepository;
    private final HerosFactory herosFactory;

    public HerosService(HerosRepository herosRepository, CatalogueEquipement catalogue) {
        this.herosRepository = herosRepository;
        this.herosFactory = new HerosFactory(herosRepository, catalogue);
    }

    /** H1 : le héros appartient au joueur connecté ; une création refusée ne crée rien. */
    public Heros creerHeros(UUID joueurId, String nom, String espece, String classe,
                            Map<TypeCaracteristique, Integer> caracteristiques) {
        EspecesEnum especeChoisie = EspecesEnum.depuisCode(espece)
                .orElseThrow(() -> new RequeteInvalideException("Espèce inconnue : " + espece));
        ClasseHeros classeChoisie = ClasseHeros.depuisCode(classe)
                .orElseThrow(() -> new RequeteInvalideException("Classe inconnue : " + classe));

        Heros heros = herosFactory.creer(joueurId, nom, especeChoisie, classeChoisie, caracteristiques);
        herosRepository.sauvegarder(heros);
        return heros;
    }

    /** H2 : seulement les héros du joueur connecté, du plus ancien au plus récent ; liste vide sans héros. */
    public List<Heros> listerHeros(UUID joueurId) {
        return herosRepository.trouverParProprietaire(joueurId);
    }
}