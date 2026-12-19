package com.devtec.stages.entity;

import jakarta.persistence.*;

/**
 * Stagiaire = candidat dont la candidature a été acceptée (classe ajoutée au diagramme,
 * voir « Hypothèses » du README). Il est créé automatiquement par
 * CandidatureService.accepterCandidature() et peut ensuite recevoir un compte STAGIAIRE.
 */
@Entity
@Table(name = "stagiaire")
@DiscriminatorValue("STAGIAIRE")
public class Stagiaire extends Utilisateur {

    /** Niveau d'études du stagiaire (repris de sa candidature). */
    @ManyToOne
    @JoinColumn(name = "niveau_etudes_id")
    private NiveauEtudes niveauEtudes;

    /** Candidature acceptée qui a donné lieu au stage (peut être nulle si saisi à la main par le RH). */
    @OneToOne
    @JoinColumn(name = "candidature_id", unique = true)
    private Candidature candidature;

    public Stagiaire() { }

    public Stagiaire(String nom, String prenom, String adresse, String email, String telephone) {
        super(nom, prenom, adresse, email, telephone);
    }

    public NiveauEtudes getNiveauEtudes() { return niveauEtudes; }
    public void setNiveauEtudes(NiveauEtudes niveauEtudes) { this.niveauEtudes = niveauEtudes; }
    public Candidature getCandidature() { return candidature; }
    public void setCandidature(Candidature candidature) { this.candidature = candidature; }
}
