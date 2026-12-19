package com.devtec.stages.entity;

import jakarta.persistence.*;

/**
 * Classe Mentor du diagramme : membre d'une équipe technique qui encadre des projets.
 * Association Mentor 1 ── 0..* ProjetStage (côté propriétaire : ProjetStage.mentor).
 */
@Entity
@Table(name = "mentor")
@DiscriminatorValue("MENTOR")
public class Mentor extends Utilisateur {

    @Column(nullable = false, length = 120)
    private String specialite;

    public Mentor() { }

    public Mentor(String nom, String prenom, String adresse, String email, String telephone, String specialite) {
        super(nom, prenom, adresse, email, telephone);
        this.specialite = specialite;
    }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
}
