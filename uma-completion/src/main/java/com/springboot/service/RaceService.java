package com.springboot.service;

import com.springboot.entity.Character;
import com.springboot.entity.Race;
import com.springboot.entity.RaceRecord;
import com.springboot.repository.RaceRecordRepository;
import com.springboot.repository.RaceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional

public class RaceService {

    private final RaceRepository raceRepository;
    private final RaceRecordRepository recordRepository;
    private final CharacterService characterService;

    public RaceService(
            RaceRepository raceRepository,
            RaceRecordRepository recordRepository,
            CharacterService characterService
    ) {
        this.raceRepository = raceRepository;
        this.recordRepository = recordRepository;
        this.characterService = characterService;
    }

    @Transactional(readOnly = true)
    public List<Race> findAll() {
        return raceRepository
                .findAllByOrderByMonthAscTurnAscNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Race> findByGrade(Race.Grade grade) {
        return raceRepository
                .findByGradeOrderByMonthAscTurnAscNameAsc(grade);
    }

    public void updateVictory(
            Long userId,
            Long characterId,
            String victoryGroupKey,
            boolean won
    ) {

        // 캐릭터 소유권 확인
        Character character =
                characterService.getOwnedCharacter(
                        userId,
                        characterId
                );

        // 실제 등록된 레이스인지 확인
        boolean exists = raceRepository.findAll()
                .stream()
                .anyMatch(race ->
                        race.getVictoryGroupKey()
                                .equals(victoryGroupKey)
                );

        if (!exists) {
            throw new IllegalArgumentException(
                    "존재하지 않는 레이스입니다."
            );
        }

        // 기존 기록 조회
        RaceRecord record = recordRepository
                .findByCharacterIdAndVictoryGroupKey(
                        characterId,
                        victoryGroupKey
                )
                .orElseGet(() ->
                        new RaceRecord(
                                character,
                                victoryGroupKey,
                                false
                        )
                );

        record.changeWon(won);

        recordRepository.save(record);
    }
    
}
