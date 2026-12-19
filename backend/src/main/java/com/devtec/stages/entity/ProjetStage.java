package com.devtec.stages.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;

/**
 * Classe ProjetStage du diagramme (fiche de description d'un projet — Annexe 1 de l'énoncé).
 *
 * Associations :
 *  - Mentor 1 ── 0..* ProjetStage                        → champ mentor
 *  - ProjetStage 0..* ── 1..* NiveauEtudes               → table de jointure projet_niveau
 *  - ProjetStage ── Competence via la classe d'association CompetenceProjet (poids)
 *  - ProjetStage ◆── 0..* Tache  (COMPOSITION : supprimer le projet supprime ses tâches,
 *    d'où cascade = ALL + orphanRemoval = true, et ON DELETE CASCADE dans schema.sql)
 */
@Entity
@Table(name = "projet_stage")
public class ProjetStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    /** Objectifs du projet, un par ligne (séparateur "\n"). Exposés en tableau par l'API. */
    @Column(length = 2000)
    private String objectifs;

    /** Le projet apparaît dans le catalogue public seulement s'il est publié. */
    @Column(nullable = false)
    private boolean publie = false;

    /** Date limite de réception des candidatures fixée par le service RH. */
    @Column(name = "date_limite")
    private LocalDate dateLimite;

    @ManyToOne
    @JoinColumn(name = "mentor_id")
    private Mentor mentor;

    @ManyToMany
    @JoinTable(name = "projet_niveau",
            joinColumns = @JoinColumn(name = "projet_id"),
            inverseJoinColumns = @JoinColumn(name = "niveau_id"))
    private Set<NiveauEtudes> niveauxEtudes = new HashSet<>();

    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<CompetenceProjet> competencesRequises = new ArrayList<>();

    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Tache> taches = new ArrayList<>();

    public ProjetStage() { }

    public ProjetStage(String titre, String description, LocalDate dateDebut, LocalDate dateFin) {
        this.titre = titre;
        this.description = description;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    /**
     * Attribut DÉRIVÉ « durée » (en mois), calculé à partir des dates et non stocké.
     * Arrondi au mois le plus proche (15 jours ou plus = un mois de plus), minimum 1.
     * Ex. : 01/06/2026 → 30/09/2026 = 3 mois et 29 jours → 4 mois.
     */
    @Transient
    public int getDuree() {
        if (dateDebut == null || dateFin == null || !dateFin.isAfter(dateDebut)) return 0;
        Period p = Period.between(dateDebut, dateFin);
        int mois = (int) p.toTotalMonths() + (p.getDays() >= 15 ? 1 : 0);
        return Math.max(1, mois);
    }

    // ---- Méthodes utilitaires pour maintenir les deux côtés des associations ----

    public void ajouterTache(Tache t) {
        t.setProjet(this);
        taches.add(t);
    }

    public void ajouterCompetence(Competence c, int poids) {
        competencesRequises.add(new CompetenceProjet(this, c, poids));
    }

    /** Objectifs sous forme de liste (découpage du texte stocké). */
    @Transient
    public List<String> getListeObjectifs() {
        if (objectifs == null || objectifs.isBlank()) return new ArrayList<>();
        return Arrays.stream(objectifs.split("\n")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public void setListeObjectifs(List<String> liste) {
        this.objectifs = liste == null ? null : String.join("\n", liste);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public String getObjectifs() { return objectifs; }
    public void setObjectifs(String objectifs) { this.objectifs = objectifs; }
    public boolean isPublie() { return publie; }
    public void setPublie(boolean publie) { this.publie = publie; }
    public LocalDate getDateLimite() { return dateLimite; }
    public void setDateLimite(LocalDate dateLimite) { this.dateLimite = dateLimite; }
    public Mentor getMentor() { return mentor; }
    public void setMentor(Mentor mentor) { this.mentor = mentor; }
    public Set<NiveauEtudes> getNiveauxEtudes() { return niveauxEtudes; }
    public void setNiveauxEtudes(Set<NiveauEtudes> niveauxEtudes) { this.niveauxEtudes = niveauxEtudes; }
    public List<CompetenceProjet> getCompetencesRequises() { return competencesRequises; }
    public void setCompetencesRequises(List<CompetenceProjet> competencesRequises) { this.competencesRequises = competencesRequises; }
    public List<Tache> getTaches() { return taches; }
    public void setTaches(List<Tache> taches) { this.taches = taches; }
}
