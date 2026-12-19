package com.devtec.stages.entity;

import com.devtec.stages.entity.enums.Role;
import jakarta.persistence.*;

/**
 * Classe Compte du diagramme : identifiants de connexion (login, mdp) + rôle.
 * Le mot de passe n'est JAMAIS stocké en clair : la colonne mdp contient un hash BCrypt.
 */
@Entity
@Table(name = "compte")
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Login unique (dans les données de démo : une adresse e-mail). */
    @Column(nullable = false, unique = true, length = 120)
    private String login;

    /** Hash BCrypt du mot de passe (60 caractères). */
    @Column(nullable = false, length = 100)
    private String mdp;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /** Un compte désactivé ne peut plus se connecter. */
    @Column(nullable = false)
    private boolean actif = true;

    /** Propriétaire du compte (0..1 compte par utilisateur, côté base : colonne UNIQUE). */
    @OneToOne(optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private Utilisateur utilisateur;

    public Compte() { }

    public Compte(String login, String mdpHache, Role role, Utilisateur utilisateur) {
        this.login = login;
        this.mdp = mdpHache;
        this.role = role;
        this.utilisateur = utilisateur;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getMdp() { return mdp; }
    public void setMdp(String mdp) { this.mdp = mdp; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
}
