package com.springboot.controller;

import com.springboot.entity.Race;
import com.springboot.entity.User;
import com.springboot.repository.UserRepository;
import com.springboot.service.CharacterService;
import com.springboot.service.RaceService;
import com.springboot.repository.RaceRecordRepository;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/races")

public class RaceController {

    private final RaceService raceService;
    private final CharacterService characterService;
    private final UserRepository userRepository;
    private final RaceRecordRepository recordRepository;

    public RaceController(
            RaceService raceService,
            CharacterService characterService,
            UserRepository userRepository,
            RaceRecordRepository recordRepository
    ) {
        this.raceService = raceService;
        this.characterService = characterService;
        this.userRepository = userRepository;
        this.recordRepository = recordRepository;
    }

    private Long getUserId(UserDetails details) {
        return userRepository
                .findByUsername(details.getUsername())
                .orElseThrow()
                .getId();
    }

    @GetMapping("/{characterId}")
    public String list(
            @PathVariable Long characterId,
            @RequestParam(required = false) Race.Grade grade,
            @AuthenticationPrincipal UserDetails details,
            Model model
    ) {
        Long userId = getUserId(details);

        // 캐릭터 소유권 확인
        characterService.getOwnedCharacter(userId, characterId);

        var races = grade == null
                ? raceService.findAll()
                : raceService.findByGrade(grade);

        var records = recordRepository
                .findAllByCharacterId(characterId)
                .stream()
                .collect(Collectors.toMap(
                        r -> r.getVictoryGroupKey(),
                        r -> r.isWon()
                ));

        model.addAttribute("races", races);
        model.addAttribute("records", records);
        model.addAttribute("characterId", characterId);
        model.addAttribute("selectedGrade", grade);

        return "pages/races";
    }

    @PostMapping("/{characterId}/victory")
    public String updateVictory(
            @PathVariable Long characterId,
            @RequestParam String victoryGroupKey,
            @RequestParam boolean won,
            @AuthenticationPrincipal UserDetails details
    ) {
        raceService.updateVictory(
                getUserId(details),
                characterId,
                victoryGroupKey,
                won
        );

        return "redirect:/races/" + characterId;
    }
	
}
