package com.devtec.stages.repository;

import com.devtec.stages.entity.NiveauEtudes;
import com.devtec.stages.entity.enums.Niveau;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NiveauEtudesRepository extends JpaRepository<NiveauEtudes, Long> {

    Optional<NiveauEtudes> findByNiveau(Niveau niveau);

    List<NiveauEtudes> findAllByOrderByIdAsc();
}
