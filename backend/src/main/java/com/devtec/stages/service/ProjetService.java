package com.devtec.stages.service;

import com.devtec.stages.dto.ProjetDtos.*;
import com.devtec.stages.entity.*;
import com.devtec.stages.entity.enums.Niveau;
import com.devtec.stages.entity.enums.Role;
import com.devtec.stages.exception.AccesRefuseException;
import com.devtec.stages.exception.RegleMetierException;
import com.devtec.stages.exception.RessourceIntrouvableException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.*;
import com.devtec.stages.security.SecurityUtils;
import com.devtec.stages.security.UtilisateurConnecte;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Gestion des projets de stage (fiche projet) et de leurs tâches.
 *
 * Droits :
 *  - RESPONSABLE_RH : tous les projets (CRUD, publication, date limite, affectation du mentor) ;
 *  - MENTOR         : uniquement SES projets (création, modification, tâches) ;
 *  - public         : catalogue et détail des projets publiés.
 */
@Service
@Transactional
public class ProjetService {

    private final ProjetStageRepository projetRepository;
    private final MentorRepository mentorRepository;
    private final CompetenceRepository competenceRepository;
    private final NiveauEtudesRepository niveauRepository;
    private final TacheRepository tacheRepository;
    private final CandidatureRepository candidatureRepository;
    private final StagiaireRepository stagiaireRepository;
    private final EntityMapper mapper;

    public ProjetService(ProjetStageRepository projetRepository, MentorRepository mentorRepository,
                         CompetenceRepository competenceRepository, NiveauEtudesRepository niveauRepository,
                         TacheRepository tacheRepository, CandidatureRepository candidatureRepository,
                         StagiaireRepository stagiaireRepository, EntityMapper mapper) {
        this.projetRepository = projetRepository;
        this.mentorRepository = mentorRepository;
        this.competenceRepository = competenceRepository;
        this.niveauRepository = niveauRepository;
        this.tacheRepository = tacheRepository;
        this.candidatureRepository = candidatureRepository;
        this.stagiaireRepository = stagiaireRepository;
        this.mapper = mapper;
    }

    // ================================================================ LECTURE

    /** RH/Admin : tous les projets ; Mentor : ses projets. */
    @Transactional(readOnly = true)
    public List<ProjetDto> lister() {
        UtilisateurConnecte u = connecte();
        List<ProjetStage> projets = u.role() == Role.MENTOR
                ? projetRepository.findByMentorIdOrderByIdAsc(u.utilisateurId())
                : projetRepository.findAllByOrderByIdAsc();
        return projets.stream().map(mapper::toProjetDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ProjetDto> catalogue() {
        return projetRepository.findByPublieTrueOrderByIdAsc().stream().map(mapper::toProjetDto).toList();
    }

    /** Un projet publié est visible par tous ; un brouillon seulement par le RH, l'admin et son mentor. */
    @Transactional(readOnly = true)
    public ProjetDto detail(Long id) {
        ProjetStage p = trouver(id);
        if (!p.isPublie() && !peutVoirBrouillon(p)) {
            throw new AccesRefuseException("Ce projet n'est pas encore publié.");
        }
        return mapper.toProjetDto(p);
    }

    @Transactional(readOnly = true)
    public List<ProjetDto> projetsDuMentor(Long mentorId) {
        UtilisateurConnecte u = connecte();
        if (u.role() == Role.MENTOR && !u.utilisateurId().equals(mentorId)) {
            throw new AccesRefuseException("Vous ne pouvez consulter que vos propres projets.");
        }
        return projetRepository.findByMentorIdOrderByIdAsc(mentorId).stream().map(mapper::toProjetDto).toList();
    }

    // ================================================================ ÉCRITURE

    public ProjetDto creer(ProjetInput in) {
        GestionStagesService.validerDatesProjet(in.dateDebut(), in.dateFin());
        ProjetStage p = new ProjetStage();
        appliquer(p, in);
        UtilisateurConnecte u = connecte();
        if (u.role() == Role.MENTOR) {
            // Un mentor crée toujours un projet qu'il encadre lui-même.
            p.setMentor(mentorRepository.findById(u.utilisateurId())
                    .orElseThrow(() -> RessourceIntrouvableException.de("Mentor", u.utilisateurId())));
        } else if (in.mentorId() != null) {
            p.setMentor(trouverMentor(in.mentorId()));
        }
        return mapper.toProjetDto(projetRepository.save(p));
    }

    public ProjetDto modifier(Long id, ProjetInput in) {
        ProjetStage p = trouver(id);
        verifierDroitGestion(p);
        GestionStagesService.validerDatesProjet(in.dateDebut(), in.dateFin());
        appliquer(p, in);
        if (in.mentorId() != null && !SecurityUtils.estConnecteAvecRole(Role.MENTOR)) {
            p.setMentor(trouverMentor(in.mentorId()));
        }
        projetRepository.flush(); // applique tout de suite les contraintes (ex. UNIQUE projet/compétence)
        return mapper.toProjetDto(p);
    }

    /** Supprime le projet ET ses tâches (composition). Refusé s'il a déjà reçu des candidatures. */
    public void supprimer(Long id) {
        ProjetStage p = trouver(id);
        verifierDroitGestion(p);
        if (candidatureRepository.countByProjetId(id) > 0) {
            throw RegleMetierException.conflit("Ce projet a déjà reçu des candidatures : retirez-le du catalogue plutôt que de le supprimer.");
        }
        projetRepository.delete(p);
    }

    /** RH : publication au catalogue et date limite de réception des candidatures. */
    public ProjetDto publier(Long id, PublicationInput in) {
        ProjetStage p = trouver(id);
        if (in.publie()) {
            if (in.dateLimite() == null) throw new RegleMetierException("Indiquez une date limite avant de publier.");
            if (p.getMentor() == null) throw new RegleMetierException("Affectez un mentor au projet avant de le publier.");
        }
        p.setPublie(in.publie());
        p.setDateLimite(in.dateLimite());
        return mapper.toProjetDto(p);
    }

    /** RH : affectation (ou retrait) du mentor. Un projet publié doit toujours avoir un mentor. */
    public ProjetDto affecterMentor(Long id, Long mentorId) {
        ProjetStage p = trouver(id);
        if (mentorId == null) {
            if (p.isPublie()) throw new RegleMetierException("Un projet publié doit avoir un mentor.");
            p.setMentor(null);
        } else {
            p.setMentor(trouverMentor(mentorId));
        }
        return mapper.toProjetDto(p);
    }

    // ================================================================ TÂCHES

    @Transactional(readOnly = true)
    public List<TacheDto> listerTaches(Long projetId) {
        ProjetStage p = trouver(projetId);
        if (!peutVoirBrouillon(p)) throw new AccesRefuseException("Accès refusé aux tâches de ce projet.");
        return p.getTaches().stream().map(mapper::toTacheDto).toList();
    }

    public TacheDto ajouterTache(Long projetId, TacheInput in) {
        ProjetStage p = trouver(projetId);
        verifierDroitGestion(p);
        Tache t = new Tache(in.libelle().trim(), false);
        p.ajouterTache(t);
        return mapper.toTacheDto(tacheRepository.save(t));
    }

    public TacheDto modifierTache(Long projetId, Long tacheId, TachePatch patch) {
        ProjetStage p = trouver(projetId);
        verifierDroitGestion(p);
        Tache t = tacheRepository.findByIdAndProjetId(tacheId, projetId)
                .orElseThrow(() -> RessourceIntrouvableException.de("Tâche", tacheId));
        if (patch.libelle() != null) t.setLibelle(patch.libelle().trim());
        if (patch.terminee() != null) t.setTerminee(patch.terminee());
        return mapper.toTacheDto(t);
    }

    public void supprimerTache(Long projetId, Long tacheId) {
        ProjetStage p = trouver(projetId);
        verifierDroitGestion(p);
        Tache t = tacheRepository.findByIdAndProjetId(tacheId, projetId)
                .orElseThrow(() -> RessourceIntrouvableException.de("Tâche", tacheId));
        p.getTaches().remove(t); // orphanRemoval => DELETE
    }

    // ================================================================ utilitaires

    ProjetStage trouver(Long id) {
        return projetRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Projet", id));
    }

    private Mentor trouverMentor(Long id) {
        return mentorRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Mentor", id));
    }

    private static UtilisateurConnecte connecte() {
        return SecurityUtils.utilisateurConnecte()
                .orElseThrow(() -> new AccesRefuseException("Authentification requise."));
    }

    /** RH et admin gèrent tout ; un mentor ne gère que les projets dont il est le mentor. */
    private void verifierDroitGestion(ProjetStage p) {
        UtilisateurConnecte u = connecte();
        if (u.role() == Role.RESPONSABLE_RH || u.role() == Role.ADMIN) return;
        if (u.role() == Role.MENTOR && p.getMentor() != null && p.getMentor().getId().equals(u.utilisateurId())) return;
        throw new AccesRefuseException("Vous ne pouvez modifier que les projets dont vous êtes le mentor.");
    }

    private boolean peutVoirBrouillon(ProjetStage p) {
        Optional<UtilisateurConnecte> ou = SecurityUtils.utilisateurConnecte();
        if (ou.isEmpty()) return false;
        UtilisateurConnecte u = ou.get();
        return switch (u.role()) {
            case ADMIN, RESPONSABLE_RH -> true;
            case MENTOR -> p.getMentor() != null && p.getMentor().getId().equals(u.utilisateurId());
            case STAGIAIRE -> stagiaireRepository.findById(u.utilisateurId())
                    .map(Stagiaire::getCandidature)
                    .map(c -> Objects.equals(c.getProjet().getId(), p.getId()))
                    .orElse(false);
        };
    }

    /** Copie les champs du formulaire dans l'entité (niveaux et compétences pondérées compris). */
    private void appliquer(ProjetStage p, ProjetInput in) {
        p.setTitre(in.titre().trim());
        p.setDescription(in.description() == null ? null : in.description().trim());
        p.setDateDebut(in.dateDebut());
        p.setDateFin(in.dateFin());
        p.setListeObjectifs(in.objectifs() == null ? List.of()
                : in.objectifs().stream().filter(Objects::nonNull).map(String::trim).filter(s -> !s.isEmpty()).toList());

        var niveaux = new HashSet<NiveauEtudes>();
        for (Niveau n : new HashSet<>(in.niveaux())) {
            niveaux.add(niveauRepository.findByNiveau(n)
                    .orElseThrow(() -> RessourceIntrouvableException.de("Niveau d'études", n)));
        }
        p.getNiveauxEtudes().clear();
        p.getNiveauxEtudes().addAll(niveaux);

        // Doublons interdits : une compétence ne peut être requise qu'une fois par projet.
        long distincts = in.competencesRequises().stream().map(CompetenceRequiseInput::competenceId).distinct().count();
        if (distincts != in.competencesRequises().size()) {
            throw new RegleMetierException("Une même compétence ne peut pas être ajoutée deux fois au projet.");
        }
        // Mise à jour « en place » de la classe d'association : on retire, modifie ou ajoute.
        p.getCompetencesRequises().removeIf(cp -> in.competencesRequises().stream()
                .noneMatch(x -> x.competenceId().equals(cp.getCompetence().getId())));
        for (CompetenceRequiseInput x : in.competencesRequises()) {
            Optional<CompetenceProjet> existant = p.getCompetencesRequises().stream()
                    .filter(cp -> cp.getCompetence().getId().equals(x.competenceId())).findFirst();
            if (existant.isPresent()) {
                existant.get().setPoids(x.poids());
            } else {
                Competence c = competenceRepository.findById(x.competenceId())
                        .orElseThrow(() -> RessourceIntrouvableException.de("Compétence", x.competenceId()));
                p.ajouterCompetence(c, x.poids());
            }
        }
    }
}
