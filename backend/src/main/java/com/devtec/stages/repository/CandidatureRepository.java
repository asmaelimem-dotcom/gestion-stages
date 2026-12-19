package com.devtec.stages.repository;

import com.devtec.stages.entity.Candidature;
import com.devtec.stages.entity.enums.StatutCandidature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    List<Candidature> findByProjetId(Long projetId);

    List<Candidature> findByProjetIdIn(Collection<Long> projetIds);

    List<Candidature> findByEmailIgnoreCaseOrderByDateCandidatureDesc(String email);

    long countByStatut(StatutCandidature statut);

    long countByProjetId(Long projetId);

    /** Détection des doublons : même e-mail déjà candidat au même projet. */
    boolean existsByEmailIgnoreCaseAndProjetId(String email, Long projetId);

    @Query("select count(c) from Candidature c join c.competences k where k.id = :competenceId")
    long countUtilisationsCompetence(@Param("competenceId") Long competenceId);

    long countByNiveauEtudesId(Long niveauId);
}
