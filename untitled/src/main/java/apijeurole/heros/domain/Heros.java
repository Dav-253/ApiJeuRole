package apijeurole.heros.domain;

import apijeurole.commun.domain.LanceurDes;
import apijeurole.heros.domain.caracteristique.Caracteristiques;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.classe.ClasseHeros;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.Armure;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.equipement.Inventaire;
import apijeurole.heros.domain.equipement.PotionSoin;
import apijeurole.heros.domain.espece.Espece;
import apijeurole.heros.domain.exception.CapaciteDejaUtiliseeException;
import apijeurole.heros.domain.exception.ClasseNonAutoriseeException;
import apijeurole.heros.domain.exception.DejaEnGardeException;
import apijeurole.heros.domain.exception.EquipementNonPermisException;
import apijeurole.heros.domain.exception.HerosHorsCombatException;
import apijeurole.heros.domain.exception.ObjetNonPossedeException;
import apijeurole.heros.domain.exception.ObjetNonUtilisableException;
import apijeurole.heros.domain.valeur.EtatDeCombat;
import apijeurole.heros.domain.valeur.Niveau;
import apijeurole.heros.domain.valeur.Nom;
import apijeurole.heros.domain.valeur.PointVie;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Heros {
    public static final int CLASSE_ARMURE_SANS_ARMURE = 10;

    public static final int EXPERIENCE_PAR_ELIMINATION = 300;

    public static final int BONUS_CLASSE_ARMURE_EN_GARDE = 2;

    private final UUID id;
    private final UUID proprietaireId;
    private final Nom nom;
    private final Espece espece;
    private final ClasseHeros classeHeros;
    private final Caracteristiques caracteristiques;
    private final Niveau niveau;
    private final PointVie pvHeros;
    private final Inventaire inventaire = new Inventaire();
    private final EtatDeCombat etatDeCombat = new EtatDeCombat();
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

    public void recevoirEquipementDeDepart(Arme arme, Armure armure) {
        inventaire.ajouter(arme);
        inventaire.ajouter(armure);
        this.armeEquipee = arme;
        this.armureEquipee = armure;
    }

    public void ajouterALInventaire(Equipement equipement) {
        inventaire.ajouter(equipement);
    }

    public void equiperArme(Equipement equipement) {
        if (!(equipement instanceof Arme arme)) {
            verifierPossede(equipement);
            throw new EquipementNonPermisException("Cet équipement n'est pas une arme : " + equipement.id());
        }
        verifierPeutEquiper(arme);
        this.armeEquipee = arme;
    }

    public void equiperArmure(Equipement equipement) {
        if (!(equipement instanceof Armure armure)) {
            verifierPossede(equipement);
            throw new EquipementNonPermisException("Cet équipement n'est pas une armure : " + equipement.id());
        }
        verifierPeutEquiper(armure);
        this.armureEquipee = armure;
    }

    public void retirerArme() {
        this.armeEquipee = null;
    }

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

    public boolean aFui() { return etatDeCombat.aFui(); }

    public boolean peutCombattre() { return !estHorsCombat() && !aFui(); }

    public void fuir() {
        etatDeCombat.fuir();
    }

    public boolean estEnGarde() { return etatDeCombat.enGarde(); }

    public void seMettreEnGarde() {
        if (estEnGarde()) {
            throw new DejaEnGardeException();
        }
        etatDeCombat.leverLaGarde();
    }

    public void baisserLaGarde() {
        etatDeCombat.baisserLaGarde();
    }

    public boolean tirPrecisUtilise() { return etatDeCombat.tirPrecisUtilise(); }

    public void preparerTirPrecis() {
        if (classeHeros != ClasseHeros.RODEUR) {
            throw new ClasseNonAutoriseeException();
        }
        if (tirPrecisUtilise()) {
            throw new CapaciteDejaUtiliseeException();
        }
        etatDeCombat.utiliserTirPrecis();
    }

    public List<Equipement> getInventaire() { return inventaire.objets(); }

    public Optional<Arme> getArmeEquipee() { return Optional.ofNullable(armeEquipee); }

    public Optional<Armure> getArmureEquipee() { return Optional.ofNullable(armureEquipee); }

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

    public int boire(PotionSoin potion, LanceurDes lanceur) {
        verifierPossede(potion);
        int soin = potion.lancerSoin(lanceur);
        inventaire.retirerUnExemplaire(potion.id());
        return pvHeros.guerrir(soin);
    }

    public Arme getArmeDeCombat() {
        return armeEquipee != null ? armeEquipee : Arme.POINGS;
    }

    public boolean recevoirSiPlace(Equipement equipement) {
        if (inventaire.estPlein()) {
            return false;
        }
        inventaire.ajouter(equipement);
        return true;
    }

    public int gagnerExperience(int quantite) {
        int niveauxGagnes = niveau.ajoutXp(quantite);
        for (int i = 0; i < niveauxGagnes; i++) {
            pvHeros.augmenterMax(Math.max(1,
                    classeHeros.getPvDeBase() / 2 + getModificateur(TypeCaracteristique.CONSTITUTION)));
        }
        return niveauxGagnes;
    }

    public void subirDegats(int quantite) {
        pvHeros.subirDegat(quantite);
    }

    public void recupererTousSesPv() {
        pvHeros.restaurerTout();
    }

    public void terminerPartie() {
        recupererTousSesPv();
        etatDeCombat.reinitialiser();
    }

    public int getClasseArmure() {
        return classeArmureDeBase() + (estEnGarde() ? BONUS_CLASSE_ARMURE_EN_GARDE : 0);
    }

    private int classeArmureDeBase() {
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
