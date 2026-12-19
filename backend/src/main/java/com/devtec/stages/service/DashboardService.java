package com.devtec.stages.service;

import com.devtec.stages.entity.Candidature;
import com.devtec.stages.entity.ProjetStage;
import com.devtec.stages.entity.enums.Role;
import com.devtec.stages.entity.enums.StatutCandidature;
import com.devtec.stages.exception.AccesRefuseException;
import com.devtec.stages.repository.*;
import com.devtec.stages.security.SecurityUtils;
import com.devtec.stages.security.UtilisateurConnecte;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/** Statistiques du tableau de bord, adaptées au rôle de l'utilisateur connecté (GET /api/dashboard). */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ProjetStageRepository projetRepository;
    private final CandidatureRepository candidatureRepository;
    private final ConventionStageRepository conventionRepository;
    private final CompteRepository compteRepository;
    private final StagiaireRepository stagiaireRepository;

    public DashboardService(ProjetStageRepository projetRepository, CandidatureRepository candidatureRepository,
                            ConventionStageRepository conventionRepository, CompteRepository compteRepository,
                            StagiaireRepository stagiaireRepository) {
        this.projetRepository = projetRepository;
        this.candidatureRepository = candidatureRepository;
        this.conventionRepository = conventionRepository;
        this.compteRepository = compteRepository;
        this.stagiaireRepository = stagiaireRepository;
    }

    public Map<String, Object> statistiques() {
        UtilisateurConnecte u = SecurityUtils.utilisateurConnecte()
                .orElseThrow(() -> new AccesRefuseException("Authentification requise."));
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("role", u.role());
        switch (u.role()) {
            case ADMIN -> {
                stats.put("comptes", compteRepository.count());
                Map<String, Long> parRole = new LinkedHashMap<>();
                for (Role r : Role.values()) parRole.put(r.name(), compteRepository.countByRole(r));
                stats.put("comptesParRole", parRole);
                stats.put("comptesInactifs", compteRepository.findAll().stream().filter(c -> !c.isActif()).count());
            }
            case RESPONSABLE_RH -> {
                List<ProjetStage> projets = projetRepository.findAllByOrderByIdAsc();
                List<Candidature> cands = candidatureRepository.findAll();
                stats.put("projets", projets.size());
                stats.put("projetsPublies", projets.stream().filter(ProjetStage::isPublie).count());
                stats.put("candidatures", cands.size());
                stats.put("acceptees", candidatureRepository.countByStatut(StatutCandidature.ACCEPTEE));
                stats.put("conventions", conventionRepository.count());
                Map<String, Long> parStatut = new LinkedHashMap<>();
                for (StatutCandidature s : StatutCandidature.values()) parStatut.put(s.name(), candidatureRepository.countByStatut(s));
                stats.put("parStatut", parStatut);
                List<Map<String, Object>> parProjet = new ArrayList<>();
                for (ProjetStage p : projets) {
                    parProjet.add(Map.<String, Object>of("projetId", p.getId(), "titre", p.getTitre(),
                            "total", candidatureRepository.countByProjetId(p.getId())));
                }
                stats.put("parProjet", parProjet);
            }
            case MENTOR -> {
                List<ProjetStage> projets = projetRepository.findByMentorIdOrderByIdAsc(u.utilisateurId());
                List<Long> ids = projets.stream().map(ProjetStage::getId).toList();
                stats.put("projets", projets.size());
                stats.put("stagiaires", ids.isEmpty() ? 0 : candidatureRepository.findByProjetIdIn(ids).stream()
                        .filter(c -> c.getStatut() == StatutCandidature.ACCEPTEE).count());
                stats.put("taches", projets.stream().mapToInt(p -> p.getTaches().size()).sum());
                stats.put("tachesTerminees", projets.stream().flatMap(p -> p.getTaches().stream()).filter(t -> t.isTerminee()).count());
            }
            case STAGIAIRE -> stagiaireRepository.findById(u.utilisateurId()).ifPresent(s -> {
                if (s.getCandidature() != null) {
                    ProjetStage p = s.getCandidature().getProjet();
                    stats.put("projet", p.getTitre());
                    stats.put("taches", p.getTaches().size());
                    stats.put("progression", GestionStagesService.calculerProgression(p.getTaches()));
                    stats.put("convention", conventionRepository.findByCandidatureId(s.getCandidature().getId())
                            .map(c -> c.getNumero()).orElse(null));
                }
            });
        }
        return stats;
    }
}
