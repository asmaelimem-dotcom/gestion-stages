package com.devtec.stages.repository;

import com.devtec.stages.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès générique à tous les utilisateurs (tous sous-types confondus). */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    List<Utilisateur> findByEmailIgnoreCase(String email);
}
