package com.springboot.service;

import com.springboot.repository.RaceRecordRepository;
import com.springboot.repository.RaceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service

public class ProgressService {

    private final RaceRepository raceRepository;
    private final RaceRecordRepository recordRepository;

    public ProgressService(
            RaceRepository raceRepository,
            RaceRecordRepository recordRepository
    ) {
        this.raceRepository = raceRepository;
        this.recordRepository = recordRepository;
    }

    @Transactional(readOnly = true)
    public Progress calculate(Long characterId) {

        // 전체 고유 레이스 수
        long total = raceRepository.findAll()
                .stream()
                .map(race -> race.getVictoryGroupKey())
                .distinct()
                .count();

        // 캐릭터의 우승한 고유 레이스 수
        long won = recordRepository
                .countByCharacterIdAndWonTrue(characterId);

        double percentage = total == 0
                ? 0.0
                : (double) won / total * 100.0;

        return new Progress(
                total,
                won,
                total - won,
                Math.round(percentage * 100.0) / 100.0
        );
    }

    public record Progress(
            long total,
            long won,
            long remaining,
            double percentage
    ) {}
    
}
