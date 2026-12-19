package com.devtec.stages.entity;

import com.devtec.stages.entity.enums.Niveau;
import jakarta.persistence.*;

/** Classe NiveauEtudes du diagramme : LICENCE, MASTERE ou INGENIEUR (une ligne par niveau). */
@Entity
@Table(name = "niveau_etudes")
public class NiveauEtudes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 20)
    private Niveau niveau;

    public NiveauEtudes() { }

    public NiveauEtudes(Niveau niveau) { this.niveau = niveau; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Niveau getNiveau() { return niveau; }
    public void setNiveau(Niveau niveau) { this.niveau = niveau; }
}
