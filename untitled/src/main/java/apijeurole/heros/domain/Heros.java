package apijeurole.heros.domain;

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
import apijeurole.heros.domain.espece.Espece;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Heros {

    /** Classe d'armure sans armure : 10 + modificateur de Dextérité. */
    public static final int CLASSE_ARMURE_SANS_ARMURE = 10;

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
