package com.devtec.stages.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Classe AgentRH du diagramme (membre du service RH). Hérite nom, prénom, email… de Utilisateur. */
@Entity
@Table(name = "agent_rh")
@DiscriminatorValue("AGENT_RH")
public class AgentRH extends Utilisateur {

    public AgentRH() { }

    public AgentRH(String nom, String prenom, String adresse, String email, String telephone) {
        super(nom, prenom, adresse, email, telephone);
    }
}
