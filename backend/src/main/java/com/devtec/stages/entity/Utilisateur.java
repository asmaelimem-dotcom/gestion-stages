package com.devtec.stages.entity;

import jakarta.persistence.*;

/**
 * Personne connue de la plateforme (informations personnelles gérées par le service RH :
 * nom, prénom, adresse, email, téléphone — cf. énoncé).
 *
 * Choix de modélisation : classe abstraite avec héritage JOINED.
 *  - table "utilisateur"   : colonnes communes ;
 *  - tables filles          : agent_rh, mentor, stagiaire, administrateur (même id).
 *
 * La contrainte {XOR, totalité} du diagramme (un Compte appartient SOIT à un AgentRH,
 * SOIT à un Mentor) est ainsi garantie par construction : un compte référence UN seul
 * utilisateur, qui est d'UN seul sous-type.
 */
@Entity
@Table(name = "utilisateur")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type_utilisateur", length = 20)
public abstract class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(length = 255)
    private String adresse;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(length = 30)
    private String telephone;

    protected Utilisateur() { }

    protected Utilisateur(String nom, String prenom, String adresse, String email, String telephone) {
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.email = email;
        this.telephone = telephone;
    }

    /** Copie les informations personnelles d'un autre utilisateur (utile lors d'un changement de rôle). */
    public void copierInfosDe(Utilisateur autre) {
        this.nom = autre.nom;
        this.prenom = autre.prenom;
        this.adresse = autre.adresse;
        this.email = autre.email;
        this.telephone = autre.telephone;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
}
