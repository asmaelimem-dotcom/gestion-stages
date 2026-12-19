package com.devtec.stages.service;

import com.devtec.stages.dto.PersonneDtos.PersonneInput;
import com.devtec.stages.dto.UtilisateurDto;
import com.devtec.stages.entity.*;
import com.devtec.stages.exception.RegleMetierException;
import com.devtec.stages.exception.RessourceIntrouvableException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestion des INFORMATIONS PERSONNELLES par le service RH (énoncé : nom, prénom, adresse,
 * e-mail, téléphone) pour les mentors, les stagiaires et les agents RH.
 */
@Service
@Transactional
public class PersonneService {

    private final MentorRepository mentorRepository;
    private final StagiaireRepository stagiaireRepository;
    private final AgentRHRepository agentRHRepository;
    private final ProjetStageRepository projetRepository;
    private final CompteRepository compteRepository;
    private final NiveauEtudesRepository niveauRepository;
    private final EntityMapper mapper;

    public PersonneService(MentorRepository mentorRepository, StagiaireRepository stagiaireRepository,
                           AgentRHRepository agentRHRepository, ProjetStageRepository projetRepository,
                           CompteRepository compteRepository, NiveauEtudesRepository niveauRepository,
                           EntityMapper mapper) {
        this.mentorRepository = mentorRepository;
        this.stagiaireRepository = stagiaireRepository;
        this.agentRHRepository = agentRHRepository;
        this.projetRepository = projetRepository;
        this.compteRepository = compteRepository;
        this.niveauRepository = niveauRepository;
        this.mapper = mapper;
    }

    // ================================================================ MENTORS

    @Transactional(readOnly = true)
    public List<UtilisateurDto> listerMentors() {
        return mentorRepository.findAllByOrderByNomAsc().stream().map(mapper::toUtilisateurDto).toList();
    }

    public UtilisateurDto creerMentor(PersonneInput in) {
        Mentor m = new Mentor();
        appliquer(m, in);
        m.setSpecialite(specialiteObligatoire(in));
        return mapper.toUtilisateurDto(mentorRepository.save(m));
    }

    public UtilisateurDto modifierMentor(Long id, PersonneInput in) {
        Mentor m = mentorRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Mentor", id));
        appliquer(m, in);
        m.setSpecialite(specialiteObligatoire(in));
        return mapper.toUtilisateurDto(m);
    }

    /** Un mentor qui encadre encore des projets ne peut pas être supprimé (multiplicité « 1 » côté mentor). */
    public void supprimerMentor(Long id) {
        Mentor m = mentorRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Mentor", id));
        if (projetRepository.countByMentorId(id) > 0) {
            throw RegleMetierException.conflit("Ce mentor encadre encore des projets : réaffectez-les avant de le supprimer.");
        }
        supprimerAvecCompte(m);
        mentorRepository.delete(m);
    }

    // ================================================================ STAGIAIRES

    @Transactional(readOnly = true)
    public List<UtilisateurDto> listerStagiaires() {
        return stagiaireRepository.findAllByOrderByNomAsc().stream().map(mapper::toUtilisateurDto).toList();
    }

    public UtilisateurDto creerStagiaire(PersonneInput in) {
        Stagiaire s = new Stagiaire();
        appliquer(s, in);
        appliquerNiveau(s, in);
        return mapper.toUtilisateurDto(stagiaireRepository.save(s));
    }

    public UtilisateurDto modifierStagiaire(Long id, PersonneInput in) {
        Stagiaire s = stagiaireRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Stagiaire", id));
        appliquer(s, in);
        appliquerNiveau(s, in);
        return mapper.toUtilisateurDto(s);
    }

    public void supprimerStagiaire(Long id) {
        Stagiaire s = stagiaireRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Stagiaire", id));
        supprimerAvecCompte(s);
        stagiaireRepository.delete(s);
    }

    // ================================================================ AGENTS RH

    @Transactional(readOnly = true)
    public List<UtilisateurDto> listerAgentsRH() {
        return agentRHRepository.findAllByOrderByNomAsc().stream().map(mapper::toUtilisateurDto).toList();
    }

    public UtilisateurDto creerAgentRH(PersonneInput in) {
        AgentRH a = new AgentRH();
        appliquer(a, in);
        return mapper.toUtilisateurDto(agentRHRepository.save(a));
    }

    public UtilisateurDto modifierAgentRH(Long id, PersonneInput in) {
        AgentRH a = agentRHRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Agent RH", id));
        appliquer(a, in);
        return mapper.toUtilisateurDto(a);
    }

    public void supprimerAgentRH(Long id) {
        AgentRH a = agentRHRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Agent RH", id));
        supprimerAvecCompte(a);
        agentRHRepository.delete(a);
    }

    // ================================================================ utilitaires

    private static void appliquer(Utilisateur u, PersonneInput in) {
        u.setNom(in.nom().trim());
        u.setPrenom(in.prenom().trim());
        u.setEmail(in.email().trim());
        u.setTelephone(in.telephone());
        u.setAdresse(in.adresse());
    }

    private static String specialiteObligatoire(PersonneInput in) {
        if (in.specialite() == null || in.specialite().isBlank()) {
            throw new RegleMetierException("La spécialité est obligatoire.");
        }
        return in.specialite().trim();
    }

    private void appliquerNiveau(Stagiaire s, PersonneInput in) {
        if (in.niveauEtudes() != null) {
            s.setNiveauEtudes(niveauRepository.findByNiveau(in.niveauEtudes())
                    .orElseThrow(() -> RessourceIntrouvableException.de("Niveau d'études", in.niveauEtudes())));
        }
    }

    /** Supprimer une personne supprime aussi son compte éventuel (sinon le compte n'aurait plus de propriétaire). */
    private void supprimerAvecCompte(Utilisateur u) {
        compteRepository.findByUtilisateurId(u.getId()).ifPresent(compteRepository::delete);
        compteRepository.flush();
    }
}
