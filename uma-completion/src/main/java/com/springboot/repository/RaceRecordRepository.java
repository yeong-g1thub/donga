package com.springboot.repository;

import com.springboot.entity.RaceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RaceRecordRepository extends JpaRepository<RaceRecord, Long> {

    List<RaceRecord> findAllByCharacterId(Long characterId);

    Optional<RaceRecord> findByCharacterIdAndVictoryGroupKey(
            Long characterId,
            String victoryGroupKey
    );

    long countByCharacterIdAndWonTrue(Long characterId);
    
}
