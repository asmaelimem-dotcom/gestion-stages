package com.devtec.stages.repository;

import com.devtec.stages.entity.Compte;
import com.devtec.stages.entity.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Accès aux comptes. Spring Data génère les requêtes à partir du nom des méthodes. */
public interface CompteRepository extends JpaRepository<Compte, Long> {

    Optional<Compte> findByLogin(String login);

    boolean existsByLogin(String login);

    Optional<Compte> findByUtilisateurId(Long utilisateurId);

    long countByRole(Role role);
}
