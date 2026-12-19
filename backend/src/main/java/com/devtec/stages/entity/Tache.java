package com.devtec.stages.entity;

import jakarta.persistence.*;

/**
 * Classe Tâche du diagramme : fonctionnalité à développer dans un projet.
 * Partie de la composition ProjetStage ◆── Tache. L'attribut « terminee » permet au mentor
 * de suivre l'avancement du stagiaire (ajout par rapport au diagramme, voir Hypothèses).
 */
@Entity
@Table(name = "tache")
public class Tache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String libelle;

    @Column(nullable = false)
    private boolean terminee = false;

    @ManyToOne(optional = false)
    @JoinColumn(name = "projet_id", nullable = false)
    private ProjetStage projet;

    public Tache() { }

    public Tache(String libelle, boolean terminee) {
        this.libelle = libelle;
        this.terminee = terminee;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public boolean isTerminee() { return terminee; }
    public void setTerminee(boolean terminee) { this.terminee = terminee; }
    public ProjetStage getProjet() { return projet; }
    public void setProjet(ProjetStage projet) { this.projet = projet; }
}
