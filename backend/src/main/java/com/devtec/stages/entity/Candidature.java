package com.devtec.stages.entity;

import com.devtec.stages.entity.enums.StatutCandidature;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe Candidature du diagramme.
 *
 * Associations :
 *  - Candidature 0..* ── 1 ProjetStage
 *  - Candidature 0..* ── 1 NiveauEtudes
 *  - Candidature 0..* ── 1..* Competence  (table candidature_competence)
 *  - Candidature 1 ── 0..1 ConventionStage (côté propriétaire : ConventionStage.candidature)
 *
 * L'attribut /score est DÉRIVÉ : il n'est pas stocké en base, il est calculé à la demande par
 * GestionStagesService.calculerScore(...) (voir le mapper).
 */
@Entity
@Table(name = "candidature")
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom_candidate", nullable = false, length = 80)
    private String nomCandidate;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(length = 255)
    private String adresse;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(length = 30)
    private String telephone;

    @Column(name = "date_candidature", nullable = false)
    private LocalDate dateCandidature;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCandidature statut = StatutCandidature.EN_ATTENTE;

    /** Nom du fichier CV déposé (le fichier lui-même n'est pas stocké — voir Hypothèses). */
    @Column(name = "cv_nom", length = 255)
    private String cvNom;

    @ManyToOne(optional = false)
    @JoinColumn(name = "projet_id", nullable = false)
    private ProjetStage projet;

    @ManyToOne(optional = false)
    @JoinColumn(name = "niveau_etudes_id", nullable = false)
    private NiveauEtudes niveauEtudes;

    @ManyToMany
    @JoinTable(name = "candidature_competence",
            joinColumns = @JoinColumn(name = "candidature_id"),
            inverseJoinColumns = @JoinColumn(name = "competence_id"))
    private List<Competence> competences = new ArrayList<>();

    public Candidature() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNomCandidate() { return nomCandidate; }
    public void setNomCandidate(String nomCandidate) { this.nomCandidate = nomCandidate; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public LocalDate getDateCandidature() { return dateCandidature; }
    public void setDateCandidature(LocalDate dateCandidature) { this.dateCandidature = dateCandidature; }
    public StatutCandidature getStatut() { return statut; }
    public void setStatut(StatutCandidature statut) { this.statut = statut; }
    public String getCvNom() { return cvNom; }
    public void setCvNom(String cvNom) { this.cvNom = cvNom; }
    public ProjetStage getProjet() { return projet; }
    public void setProjet(ProjetStage projet) { this.projet = projet; }
    public NiveauEtudes getNiveauEtudes() { return niveauEtudes; }
    public void setNiveauEtudes(NiveauEtudes niveauEtudes) { this.niveauEtudes = niveauEtudes; }
    public List<Competence> getCompetences() { return competences; }
    public void setCompetences(List<Competence> competences) { this.competences = competences; }
}
