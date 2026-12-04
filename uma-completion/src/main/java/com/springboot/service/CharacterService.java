package com.springboot.service;

import com.springboot.entity.Character;
import com.springboot.entity.User;
import com.springboot.repository.CharacterRepository;
import com.springboot.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional

public class CharacterService {

    private final CharacterRepository characterRepository;
    private final UserRepository userRepository;

    public CharacterService(
            CharacterRepository characterRepository,
            UserRepository userRepository
    ) {
        this.characterRepository = characterRepository;
        this.userRepository = userRepository;
    }

    public Character create(Long userId, String name) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("회원이 없습니다."));

        Character character = new Character(name, user);

        return characterRepository.save(character);
    }

    @Transactional(readOnly = true)
    public List<Character> findAll(Long userId) {
        return characterRepository.findAllByUserId(userId);
    }

    public void update(
            Long userId,
            Long characterId,
            String name
    ) {
        Character character = getOwnedCharacter(
                userId,
                characterId
        );

        character.changeName(name);
    }

    public void delete(Long userId, Long characterId) {

        Character character = getOwnedCharacter(
                userId,
                characterId
        );

        characterRepository.delete(character);
    }

    @Transactional(readOnly = true)
    public Character getOwnedCharacter(
            Long userId,
            Long characterId
    ) {
        return characterRepository
                .findByIdAndUserId(characterId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "캐릭터를 찾을 수 없거나 접근 권한이 없습니다."
                        ));
    }
    
}
