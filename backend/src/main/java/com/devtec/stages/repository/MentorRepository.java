package com.devtec.stages.repository;

import com.devtec.stages.entity.Mentor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MentorRepository extends JpaRepository<Mentor, Long> {

    List<Mentor> findAllByOrderByNomAsc();
}
