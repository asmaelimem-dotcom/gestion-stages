package com.devtec.stages.repository;

import com.devtec.stages.entity.Stagiaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StagiaireRepository extends JpaRepository<Stagiaire, Long> {

    List<Stagiaire> findAllByOrderByNomAsc();

    Optional<Stagiaire> findFirstByEmailIgnoreCase(String email);

    Optional<Stagiaire> findByCandidatureId(Long candidatureId);
}
