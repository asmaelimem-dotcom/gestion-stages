package com.devtec.stages.entity;

import jakarta.persistence.*;

/**
 * Classe d'association CompetenceProjet (ProjetStage ── Competence) portant l'attribut « poids ».
 * Le poids (1 à 5) exprime l'importance d'une compétence requise ; il pondère le score des candidatures.
 * Table : projet_competence, avec contrainte UNIQUE (projet_id, competence_id).
 */
@Entity
@Table(name = "projet_competence",
        uniqueConstraints = @UniqueConstraint(columnNames = {"projet_id", "competence_id"}))
public class CompetenceProjet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "projet_id", nullable = false)
    private ProjetStage projet;

    @ManyToOne(optional = false)
    @JoinColumn(name = "competence_id", nullable = false)
    private Competence competence;

    @Column(nullable = false)
    private int poids;

    public CompetenceProjet() { }

    public CompetenceProjet(ProjetStage projet, Competence competence, int poids) {
        this.projet = projet;
        this.competence = competence;
        this.poids = poids;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ProjetStage getProjet() { return projet; }
    public void setProjet(ProjetStage projet) { this.projet = projet; }
    public Competence getCompetence() { return competence; }
    public void setCompetence(Competence competence) { this.competence = competence; }
    public int getPoids() { return poids; }
    public void setPoids(int poids) { this.poids = poids; }
}
