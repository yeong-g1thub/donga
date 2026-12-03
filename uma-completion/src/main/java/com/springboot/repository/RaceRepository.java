package com.springboot.repository;

import com.springboot.entity.Race;
import com.springboot.entity.Race.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RaceRepository extends JpaRepository<Race, Long> {

    List<Race> findAllByOrderByMonthAscTurnAscNameAsc();

    List<Race> findByGradeOrderByMonthAscTurnAscNameAsc(
            Grade grade
    );

    List<Race> findByNameContainingIgnoreCase(String name);
    
}
