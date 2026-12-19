package com.devtec.stages.repository;

import com.devtec.stages.entity.Competence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompetenceRepository extends JpaRepository<Competence, Long> {

    List<Competence> findAllByOrderByIdAsc();

    Optional<Competence> findByLibelleIgnoreCase(String libelle);

    boolean existsByLibelleIgnoreCase(String libelle);
}
