
package com.springboot.controller;

import com.springboot.entity.Race;
import com.springboot.repository.UserRepository;
import com.springboot.repository.RaceRecordRepository;
import com.springboot.service.CharacterService;
import com.springboot.service.RaceService;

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

    // 로그인한 회원의 ID 조회
    private Long getUserId(UserDetails details) {

        return userRepository
                .findByUsername(details.getUsername())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "회원을 찾을 수 없습니다."
                        )
                )
                .getId();
    }

    // 레이스 관리용 캐릭터 선택 화면
    @GetMapping
    public String selectCharacter(
            @AuthenticationPrincipal UserDetails details,
            Model model
    ) {

        Long userId = getUserId(details);

        model.addAttribute(
                "characters",
                characterService.findAll(userId)
        );

        return "race-index";
    }

    // 선택한 캐릭터의 레이스 목록
    @GetMapping("/{characterId}")
    public String list(
            @PathVariable("characterId") Long characterId,
            @RequestParam(value = "grade", required = false)
            Race.Grade grade,
            @AuthenticationPrincipal UserDetails details,
            Model model
    ) {

        Long userId = getUserId(details);

        // 캐릭터 소유권 확인
        characterService.getOwnedCharacter(
                userId,
                characterId
        );

        // 등급에 따른 레이스 조회
        var races = grade == null
                ? raceService.findAll()
                : raceService.findByGrade(grade);

        // 해당 캐릭터의 우승 기록 조회
        Map<String, Boolean> records =
                recordRepository
                        .findAllByCharacterId(characterId)
                        .stream()
                        .collect(Collectors.toMap(
                                record -> record.getVictoryGroupKey(),
                                record -> record.isWon()
                        ));

        model.addAttribute("races", races);
        model.addAttribute("records", records);
        model.addAttribute("characterId", characterId);
        model.addAttribute("selectedGrade", grade);

        return "races";
    }

    // 레이스 우승 여부 저장
    @PostMapping("/{characterId}/victory")
    public String updateVictory(
            @PathVariable("characterId") Long characterId,
            @RequestParam("victoryGroupKey")
            String victoryGroupKey,
            @RequestParam("won") boolean won,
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
