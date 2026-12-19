package com.devtec.stages.entity;

import jakarta.persistence.*;

/** Classe Compétence du diagramme (ex. « Python », « Oracle », « API REST »). */
@Entity
@Table(name = "competence")
public class Competence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String libelle;

    public Competence() { }

    public Competence(String libelle) { this.libelle = libelle; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
}
