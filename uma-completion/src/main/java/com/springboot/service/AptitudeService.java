
package com.springboot.service;

import com.springboot.entity.Aptitude;
import com.springboot.entity.Character;
import com.springboot.repository.AptitudeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AptitudeService {

    private final AptitudeRepository aptitudeRepository;
    private final CharacterService characterService;

    public AptitudeService(
            AptitudeRepository aptitudeRepository,
            CharacterService characterService
    ) {
        this.aptitudeRepository = aptitudeRepository;
        this.characterService = characterService;
    }

    // 기존 단일 적성 수정 기능
    public void update(
            Long userId,
            Long characterId,
            Aptitude.Type type,
            Aptitude.Rank rank
    ) {

        Character character =
                characterService.getOwnedCharacter(
                        userId,
                        characterId
                );

        Aptitude aptitude = aptitudeRepository
                .findByCharacterIdAndType(characterId, type)
                .orElseGet(() ->
                        new Aptitude(character, type, rank)
                );

        aptitude.changeRank(rank);

        aptitudeRepository.save(aptitude);
    }

    // 6가지 적성을 한 번에 저장
    public void updateAll(
            Long userId,
            Long characterId,
            Map<Aptitude.Type, Aptitude.Rank> ranks
    ) {

        // 캐릭터 소유권 확인
        Character character =
                characterService.getOwnedCharacter(
                        userId,
                        characterId
                );

        // 6가지 적성값이 모두 전달되었는지 확인
        for (Aptitude.Type type : Aptitude.Type.values()) {

            if (!ranks.containsKey(type) || ranks.get(type) == null) {

                throw new IllegalArgumentException(
                        type.name() + " 적성 등급이 누락되었습니다."
                );
            }
        }

        // 기존에 저장된 적성 기록 조회
        List<Aptitude> existingAptitudes =
                aptitudeRepository.findAllByCharacterId(characterId);

        // 기존 기록을 적성 종류별로 분류
        Map<Aptitude.Type, Aptitude> existingMap =
                new EnumMap<>(Aptitude.Type.class);

        for (Aptitude aptitude : existingAptitudes) {

            existingMap.put(
                    aptitude.getType(),
                    aptitude
            );
        }

        // 저장할 전체 기록 생성
        List<Aptitude> saveList = new java.util.ArrayList<>();

        for (Aptitude.Type type : Aptitude.Type.values()) {

            Aptitude.Rank rank = ranks.get(type);

            // 기존 기록이 있다면 등급 수정
            Aptitude aptitude = existingMap.get(type);

            if (aptitude != null) {

                aptitude.changeRank(rank);

            } else {

                // 기존 기록이 없다면 새로 생성
                aptitude = new Aptitude(
                        character,
                        type,
                        rank
                );
            }

            saveList.add(aptitude);
        }

        // 6개 적성 기록을 한꺼번에 저장
        aptitudeRepository.saveAll(saveList);
    }

    // 기존 적성 조회 기능
    @Transactional(readOnly = true)
    public List<Aptitude> findAll(Long characterId) {

        return aptitudeRepository
                .findAllByCharacterId(characterId);
    }
}
