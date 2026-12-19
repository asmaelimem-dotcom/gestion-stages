package com.devtec.stages.repository;

import com.devtec.stages.entity.ConventionStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConventionStageRepository extends JpaRepository<ConventionStage, Long> {

    Optional<ConventionStage> findByNumero(String numero);

    Optional<ConventionStage> findByCandidatureId(Long candidatureId);

    boolean existsByCandidatureId(Long candidatureId);

    /** Conventions d'une même session, ex. suffixe "-6-2026" (sert à calculer le prochain rang). */
    List<ConventionStage> findByNumeroEndingWith(String suffixe);

    List<ConventionStage> findAllByOrderByIdAsc();
}
