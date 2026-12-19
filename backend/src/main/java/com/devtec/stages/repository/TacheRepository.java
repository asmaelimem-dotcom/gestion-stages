package com.devtec.stages.repository;

import com.devtec.stages.entity.Tache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TacheRepository extends JpaRepository<Tache, Long> {

    Optional<Tache> findByIdAndProjetId(Long id, Long projetId);
}
