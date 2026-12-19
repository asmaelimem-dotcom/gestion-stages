package com.devtec.stages.repository;

import com.devtec.stages.entity.AgentRH;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AgentRHRepository extends JpaRepository<AgentRH, Long> {

    List<AgentRH> findAllByOrderByNomAsc();
}
