package com.devtec.stages.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Classe ConventionStage du diagramme (Annexe 2 de l'énoncé).
 * Numéro unique au format "NN-M-AAAA" : rang du stagiaire dans la session, mois de
 * recrutement (1 ou 6), année. Ex. : 03-6-2026 = 3e étudiant recruté en juin 2026.
 * Association Candidature 1 ── 0..1 ConventionStage : candidature_id est UNIQUE.
 */
@Entity
@Table(name = "convention_stage")
public class ConventionStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation;

    @OneToOne(optional = false)
    @JoinColumn(name = "candidature_id", nullable = false, unique = true)
    private Candidature candidature;

    public ConventionStage() { }

    public ConventionStage(String numero, LocalDate dateCreation, Candidature candidature) {
        this.numero = numero;
        this.dateCreation = dateCreation;
        this.candidature = candidature;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDate dateCreation) { this.dateCreation = dateCreation; }
    public Candidature getCandidature() { return candidature; }
    public void setCandidature(Candidature candidature) { this.candidature = candidature; }
}
