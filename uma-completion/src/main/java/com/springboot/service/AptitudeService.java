package com.springboot.service;

import com.springboot.entity.Aptitude;
import com.springboot.entity.Character;
import com.springboot.repository.AptitudeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    @Transactional(readOnly = true)
    public List<Aptitude> findAll(Long characterId) {
        return aptitudeRepository
                .findAllByCharacterId(characterId);
    }
    
}
