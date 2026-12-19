package com.devtec.stages.service;

import com.devtec.stages.dto.PersonneDtos.CompteDto;
import com.devtec.stages.dto.PersonneDtos.CompteInput;
import com.devtec.stages.dto.PersonneDtos.ResetMdpResponse;
import com.devtec.stages.entity.*;
import com.devtec.stages.entity.enums.Role;
import com.devtec.stages.exception.RegleMetierException;
import com.devtec.stages.exception.RessourceIntrouvableException;
import com.devtec.stages.mapper.EntityMapper;
import com.devtec.stages.repository.CompteRepository;
import com.devtec.stages.repository.UtilisateurRepository;
import com.devtec.stages.security.SecurityUtils;
import org.hibernate.Hibernate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

/**
 * Gestion des comptes par l'ADMINISTRATEUR : création, modification, attribution du rôle,
 * activation/désactivation, réinitialisation du mot de passe, suppression.
 */
@Service
@Transactional
public class CompteService {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private final SecureRandom random = new SecureRandom();

    private final CompteRepository compteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityMapper mapper;

    public CompteService(CompteRepository compteRepository, UtilisateurRepository utilisateurRepository,
                         PasswordEncoder passwordEncoder, EntityMapper mapper) {
        this.compteRepository = compteRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CompteDto> lister() {
        return compteRepository.findAll().stream().map(mapper::toCompteDto).toList();
    }

    public CompteDto creer(CompteInput in) {
        String login = in.login().trim();
        if (compteRepository.existsByLogin(login)) {
            throw RegleMetierException.conflit("Ce login est déjà utilisé.");
        }
        if (in.mdp() == null || in.mdp().length() < 6) {
            throw new RegleMetierException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        // Rattachement automatique : si la personne existe déjà (ex. stagiaire créé lors de
        // l'acceptation de sa candidature) avec le bon type et sans compte, on la réutilise.
        Utilisateur u = utilisateurRepository.findByEmailIgnoreCase(in.email().trim()).stream()
                .map(x -> (Utilisateur) Hibernate.unproxy(x))
                .filter(x -> typeCompatible(x, in.role()))
                .filter(x -> compteRepository.findByUtilisateurId(x.getId()).isEmpty())
                .findFirst()
                .orElseGet(() -> nouvelUtilisateurPourRole(in.role(), in.specialite()));
        appliquerInfos(u, in);
        u = utilisateurRepository.save(u);
        Compte c = new Compte(login, passwordEncoder.encode(in.mdp()), in.role(), u);
        return mapper.toCompteDto(compteRepository.save(c));
    }

    /**
     * Modifie login, rôle et informations personnelles.
     * Si le nouveau rôle exige un autre type d'utilisateur (ex. AgentRH → Mentor), un nouvel
     * utilisateur du bon type est créé avec les mêmes informations et rattaché au compte
     * (l'ancien reste en base car il peut être référencé, ex. comme mentor d'un projet).
     */
    public CompteDto modifier(Long id, CompteInput in) {
        Compte c = trouver(id);
        String login = in.login().trim();
        if (!login.equals(c.getLogin()) && compteRepository.existsByLogin(login)) {
            throw RegleMetierException.conflit("Ce login est déjà utilisé.");
        }
        if (estSoiMeme(c) && in.role() != Role.ADMIN) {
            throw new RegleMetierException("Vous ne pouvez pas retirer votre propre rôle d'administrateur.");
        }
        Utilisateur u = (Utilisateur) Hibernate.unproxy(c.getUtilisateur());
        if (!typeCompatible(u, in.role())) {
            Utilisateur nouveau = nouvelUtilisateurPourRole(in.role(), in.specialite());
            nouveau.copierInfosDe(u);
            u = utilisateurRepository.save(nouveau);
            c.setUtilisateur(u);
        }
        appliquerInfos(u, in);
        c.setLogin(login);
        c.setRole(in.role());
        if (in.mdp() != null && !in.mdp().isBlank()) {
            c.setMdp(passwordEncoder.encode(in.mdp()));
        }
        return mapper.toCompteDto(c);
    }

    public void supprimer(Long id) {
        Compte c = trouver(id);
        if (estSoiMeme(c)) throw new RegleMetierException("Vous ne pouvez pas supprimer votre propre compte.");
        compteRepository.delete(c); // l'utilisateur (informations personnelles) est conservé
    }

    public CompteDto changerActif(Long id, boolean actif) {
        Compte c = trouver(id);
        if (estSoiMeme(c) && !actif) throw new RegleMetierException("Vous ne pouvez pas désactiver votre propre compte.");
        c.setActif(actif);
        return mapper.toCompteDto(c);
    }

    /** Génère un mot de passe temporaire aléatoire (renvoyé une seule fois à l'administrateur). */
    public ResetMdpResponse reinitialiserMotDePasse(Long id) {
        Compte c = trouver(id);
        StringBuilder sb = new StringBuilder("Dev");
        for (int i = 0; i < 6; i++) sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        sb.append('!');
        String tmp = sb.toString();
        c.setMdp(passwordEncoder.encode(tmp));
        return new ResetMdpResponse(tmp);
    }

    // ------------------------------------------------------------------ utilitaires

    private Compte trouver(Long id) {
        return compteRepository.findById(id).orElseThrow(() -> RessourceIntrouvableException.de("Compte", id));
    }

    private boolean estSoiMeme(Compte c) {
        return SecurityUtils.utilisateurConnecte().map(u -> u.compteId().equals(c.getId())).orElse(false);
    }

    /** Type d'utilisateur correspondant à chaque rôle (respecte la contrainte {XOR} du diagramme). */
    static Utilisateur nouvelUtilisateurPourRole(Role role, String specialite) {
        return switch (role) {
            case ADMIN -> new Administrateur();
            case RESPONSABLE_RH -> new AgentRH();
            case MENTOR -> {
                Mentor m = new Mentor();
                m.setSpecialite(specialite == null || specialite.isBlank() ? "À préciser" : specialite.trim());
                yield m;
            }
            case STAGIAIRE -> new Stagiaire();
        };
    }

    static boolean typeCompatible(Utilisateur u, Role role) {
        return switch (role) {
            case ADMIN -> u instanceof Administrateur;
            case RESPONSABLE_RH -> u instanceof AgentRH;
            case MENTOR -> u instanceof Mentor;
            case STAGIAIRE -> u instanceof Stagiaire;
        };
    }

    private static void appliquerInfos(Utilisateur u, CompteInput in) {
        u.setNom(in.nom().trim());
        u.setPrenom(in.prenom().trim());
        u.setEmail(in.email().trim());
        u.setTelephone(in.telephone());
        u.setAdresse(in.adresse());
        if (u instanceof Mentor m && in.specialite() != null && !in.specialite().isBlank()) {
            m.setSpecialite(in.specialite().trim());
        }
    }
}
