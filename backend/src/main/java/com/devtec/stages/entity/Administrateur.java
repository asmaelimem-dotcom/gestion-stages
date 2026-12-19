package com.devtec.stages.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Administrateur de la plateforme : crée les comptes et attribue les rôles (classe ajoutée au diagramme). */
@Entity
@Table(name = "administrateur")
@DiscriminatorValue("ADMIN")
public class Administrateur extends Utilisateur {

    public Administrateur() { }

    public Administrateur(String nom, String prenom, String adresse, String email, String telephone) {
        super(nom, prenom, adresse, email, telephone);
    }
}
