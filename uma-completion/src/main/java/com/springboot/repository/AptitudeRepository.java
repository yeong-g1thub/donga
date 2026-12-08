package com.springboot.repository;

import com.springboot.entity.Aptitude;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AptitudeRepository extends JpaRepository<Aptitude, Long> {

    List<Aptitude> findAllByCharacterId(Long characterId);

    Optional<Aptitude> findByCharacterIdAndType(
            Long characterId,
            Aptitude.Type type
    );
    
}
