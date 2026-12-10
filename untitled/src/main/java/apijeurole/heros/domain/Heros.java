package apijeurole.heros.domain;

import apijeurole.commun.util.LanceurDes;
import apijeurole.heros.domain.autre.Niveau;
import apijeurole.heros.domain.autre.Nom;
import apijeurole.heros.domain.autre.PointVie;
import apijeurole.heros.domain.caracteristique.Caracteristiques;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.classe.ClasseHeros;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.Armure;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.equipement.Inventaire;
import apijeurole.heros.domain.equipement.PotionSoin;
import apijeurole.heros.domain.espece.Espece;
import apijeurole.heros.domain.exception.EquipementNonPermisException;
import apijeurole.heros.domain.exception.HerosHorsCombatException;
import apijeurole.heros.domain.exception.ObjetNonPossedeException;
import apijeurole.heros.domain.exception.ObjetNonUtilisableException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Heros {

    /** Classe d'armure sans armure : 10 + modificateur de Dextérité. */
    public static final int CLASSE_ARMURE_SANS_ARMURE = 10;
    /** Expérience reçue pour avoir fait tomber un autre héros à 0 point de vie. */
    public static final int EXPERIENCE_PAR_ELIMINATION = 300;

    private final UUID id;
    private final UUID proprietaireId;
    private final Nom nom;
    private final Espece espece;
    private final ClasseHeros classeHeros;
    private final Caracteristiques caracteristiques;
    private final Niveau niveau;
    private final PointVie pvHeros;
    private final Inventaire inventaire = new Inventaire();
    private Arme armeEquipee;
    private Armure armureEquipee;

    public Heros(UUID proprietaireId, Nom nom, Espece espece, ClasseHeros classeHeros,
                 Caracteristiques caracteristiques, Niveau niveau, PointVie pvHeros) {
        this.id = UUID.randomUUID();
        this.proprietaireId = Objects.requireNonNull(proprietaireId, "Le propriétaire est obligatoire.");
        this.nom = Objects.requireNonNull(nom, "Le nom est obligatoire.");
        this.espece = Objects.requireNonNull(espece, "L'espèce est obligatoire.");
        this.classeHeros = Objects.requireNonNull(classeHeros, "La classe est obligatoire.");
        this.caracteristiques = Objects.requireNonNull(caracteristiques, "Les caractéristiques sont obligatoires.");
        this.niveau = Objects.requireNonNull(niveau, "Le niveau est obligatoire.");
        this.pvHeros = Objects.requireNonNull(pvHeros, "Les PV sont obligatoires.");
    }

    /** Équipement initial de la classe : rangé dans l'inventaire (il compte parmi les 10 objets) et déjà équipé. */
    public void recevoirEquipementDeDepart(Arme arme, Armure armure) {
        inventaire.ajouter(arme);
        inventaire.ajouter(armure);
        this.armeEquipee = arme;
        this.armureEquipee = armure;
    }

    /** H10 : l'objet n'est pas équipé automatiquement. INVENTORY_FULL (409) à 10 objets. */
    public void ajouterALInventaire(Equipement equipement) {
        inventaire.ajouter(equipement);
    }

    /**
     * H7 : le héros doit posséder l'objet, c'est une arme, et sa classe doit pouvoir l'utiliser. L'objet remplacé
     * reste dans l'inventaire ; équiper l'objet déjà porté ne change rien.
     */
    public void equiperArme(Equipement equipement) {
        if (!(equipement instanceof Arme arme)) {
            verifierPossede(equipement);
            throw new EquipementNonPermisException("Cet équipement n'est pas une arme : " + equipement.id());
        }
        verifierPeutEquiper(arme);
        this.armeEquipee = arme;
    }

    /** H7 : même règles que {@link #equiperArme} pour une armure. */
    public void equiperArmure(Equipement equipement) {
        if (!(equipement instanceof Armure armure)) {
            verifierPossede(equipement);
            throw new EquipementNonPermisException("Cet équipement n'est pas une armure : " + equipement.id());
        }
        verifierPeutEquiper(armure);
        this.armureEquipee = armure;
    }

    /** H8 : l'arme retirée reste dans l'inventaire ; sans arme, le héros se bat avec ses poings. Sans effet si rien n'est porté. */
    public void retirerArme() {
        this.armeEquipee = null;
    }

    /** H8 : sans armure, la classe d'armure est 10 + modificateur de Dextérité. Sans effet si rien n'est porté. */
    public void retirerArmure() {
        this.armureEquipee = null;
    }

    private void verifierPeutEquiper(Equipement equipement) {
        verifierPossede(equipement);
        if (!classeHeros.peutUtiliser(equipement)) {
            throw new EquipementNonPermisException("La classe " + classeHeros.getNom()
                    + " ne peut pas utiliser : " + equipement.nom());
        }
    }

    private void verifierPossede(Equipement equipement) {
        if (!inventaire.contient(equipement.id())) {
            throw new ObjetNonPossedeException(equipement.id());
        }
    }

    public UUID getId() { return id; }

    public UUID getProprietaireId() { return proprietaireId; }

    public String getNom() { return nom.getValue(); }

    public Espece getEspece() { return espece; }

    public ClasseHeros getClasseHeros() { return classeHeros; }

    public int getCaracteristiques(TypeCaracteristique type) {
        return caracteristiques.getValeur(type);
    }

    public int getModificateur(TypeCaracteristique type) {
        return caracteristiques.getModificateur(type);
    }

    public int getNiveauActuel() { return niveau.getNiveauActuel(); }

    public int getExperience() { return niveau.getXpTotal(); }

    public int getPvActuel() { return pvHeros.getPvActuel(); }

    public int getPvMax() { return pvHeros.getPvMax(); }

    public boolean estHorsCombat() { return pvHeros.estHorsCombat(); }

    /** Équipements possédés, un par exemplaire. */
    public List<Equipement> getInventaire() { return inventaire.objets(); }

    public Optional<Arme> getArmeEquipee() { return Optional.ofNullable(armeEquipee); }

    public Optional<Armure> getArmureEquipee() { return Optional.ofNullable(armureEquipee); }

    /**
     * H6 : utilise un équipement. Seule la potion de soin s'utilise ; une arme ou une armure ne s'utilise pas.
     * Un héros éliminé (0 point de vie, donc dans une partie en cours) ne peut rien utiliser.
     *
     * @return les points de vie réellement récupérés
     */
    public int utiliser(Equipement equipement, LanceurDes lanceur) {
        if (estHorsCombat()) {
            throw new HerosHorsCombatException();
        }
        verifierPossede(equipement);
        if (!(equipement instanceof PotionSoin potion)) {
            throw new ObjetNonUtilisableException("Une arme ou une armure ne s'utilise pas : " + equipement.id());
        }
        return boire(potion, lanceur);
    }

    /**
     * H6 : boit une potion de soin de l'inventaire. Le soin ne dépasse jamais les points de vie maximum (le surplus
     * est perdu) et la potion disparaît de l'inventaire dans tous les cas.
     *
     * @return les points de vie réellement récupérés
     * @throws ObjetNonPossedeException ITEM_NOT_IN_INVENTORY si le héros ne possède pas la potion
     */
    public int boire(PotionSoin potion, LanceurDes lanceur) {
        verifierPossede(potion);
        int soin = potion.lancerSoin(lanceur);
        inventaire.retirerUnExemplaire(potion.id());
        return pvHeros.guerrir(soin);
    }

    /** L'arme portée, ou les poings sans arme (H8, H9). */
    public Arme getArmeDeCombat() {
        return armeEquipee != null ? armeEquipee : Arme.POINGS;
    }

    /**
     * H9 : ajoute l'objet à l'inventaire s'il reste de la place.
     *
     * @return false (et rien n'est ajouté) si l'inventaire contient déjà 10 objets
     */
    public boolean recevoirSiPlace(Equipement equipement) {
        if (inventaire.estPlein()) {
            return false;
        }
        inventaire.ajouter(equipement);
        return true;
    }

    /**
     * H4 : ajoute de l'expérience. À chaque niveau gagné, les points de vie maximum (et actuels) augmentent de la
     * moitié des points de vie de base de la classe plus le modificateur de Constitution, minimum 1.
     *
     * @return le nombre de niveaux gagnés
     */
    public int gagnerExperience(int quantite) {
        int niveauxGagnes = niveau.ajoutXp(quantite);
        for (int i = 0; i < niveauxGagnes; i++) {
            pvHeros.augmenterMax(Math.max(1,
                    classeHeros.getPvDeBase() / 2 + getModificateur(TypeCaracteristique.CONSTITUTION)));
        }
        return niveauxGagnes;
    }

    /** H9 : les points de vie ne descendent jamais sous 0. */
    public void subirDegats(int quantite) {
        pvHeros.subirDegat(quantite);
    }

    /** P2 : à la fin d'une partie, tous les héros récupèrent tous leurs points de vie. */
    public void recupererTousSesPv() {
        pvHeros.restaurerTout();
    }

    /** 10 + modificateur de Dextérité sans armure ; sinon celle de l'armure portée. */
    public int getClasseArmure() {
        if (armureEquipee == null) {
            return CLASSE_ARMURE_SANS_ARMURE + getModificateur(TypeCaracteristique.DEXTERITE);
        }
        TypeCaracteristique ajoutee = armureEquipee.caracteristiqueAjoutee();
        return armureEquipee.classeArmure(ajoutee == null ? 0 : getModificateur(ajoutee));
    }

    @Override
    public String toString() {
        return "Heros{" + getNom() + ", " + espece.getNom() + "/" + classeHeros.getNom()
                + ", niveau " + getNiveauActuel() + "}";
    }
}