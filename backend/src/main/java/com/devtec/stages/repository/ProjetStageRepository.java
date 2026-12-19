package com.devtec.stages.repository;

import com.devtec.stages.entity.ProjetStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjetStageRepository extends JpaRepository<ProjetStage, Long> {

    List<ProjetStage> findAllByOrderByIdAsc();

    /** Catalogue public : projets publiés uniquement. */
    List<ProjetStage> findByPublieTrueOrderByIdAsc();

    List<ProjetStage> findByMentorIdOrderByIdAsc(Long mentorId);

    long countByMentorId(Long mentorId);

    /** Projets qui utilisent une compétence (pour empêcher sa suppression). */
    @Query("select count(cp) from CompetenceProjet cp where cp.competence.id = :competenceId")
    long countUtilisationsCompetence(@Param("competenceId") Long competenceId);

    @Query("select count(p) from ProjetStage p join p.niveauxEtudes n where n.id = :niveauId")
    long countUtilisationsNiveau(@Param("niveauId") Long niveauId);
}
