
package com.springboot.controller;

import com.springboot.entity.Aptitude;
import com.springboot.repository.UserRepository;
import com.springboot.service.AptitudeService;
import com.springboot.service.CharacterService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/stats")
public class StatsController {

    private final AptitudeService aptitudeService;
    private final CharacterService characterService;
    private final UserRepository userRepository;

    public StatsController(
            AptitudeService aptitudeService,
            CharacterService characterService,
            UserRepository userRepository
    ) {
        this.aptitudeService = aptitudeService;
        this.characterService = characterService;
        this.userRepository = userRepository;
    }

    // 로그인한 회원 ID 조회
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

    // 적성 관리 캐릭터 선택 화면
    @GetMapping
    public String selectCharacter(
            @AuthenticationPrincipal UserDetails details,
            Model model
    ) {

        model.addAttribute(
                "characters",
                characterService.findAll(getUserId(details))
        );

        return "stats-index";
    }

    // 선택한 캐릭터의 적성 조회
    @GetMapping("/{characterId}")
    public String stats(
            @PathVariable("characterId") Long characterId,
            @AuthenticationPrincipal UserDetails details,
            Model model
    ) {

        Long userId = getUserId(details);

        // 캐릭터 소유권 확인
        var character =
                characterService.getOwnedCharacter(
                        userId,
                        characterId
                );

        // 기존 적성 기록 조회
        List<Aptitude> aptitudes =
                aptitudeService.findAll(characterId);

        // 적성 종류별 저장 등급
        Map<Aptitude.Type, Aptitude.Rank> selectedRanks =
                new EnumMap<>(Aptitude.Type.class);

        for (Aptitude aptitude : aptitudes) {

            selectedRanks.put(
                    aptitude.getType(),
                    aptitude.getRank()
            );
        }

        model.addAttribute("character", character);
        model.addAttribute("characterId", characterId);

        model.addAttribute(
                "aptitudeTypes",
                Aptitude.Type.values()
        );

        model.addAttribute(
                "rankOptions",
                Aptitude.Rank.values()
        );

        model.addAttribute(
                "selectedRanks",
                selectedRanks
        );

        return "stats";
    }

    // 6가지 적성 일괄 저장
    @PostMapping("/{characterId}")
    public String updateAll(
            @PathVariable("characterId") Long characterId,

            @RequestParam Map<String, String> formData,

            @AuthenticationPrincipal UserDetails details
    ) {

        // 전체 적성값을 저장할 Map
        Map<Aptitude.Type, Aptitude.Rank> ranks =
                new EnumMap<>(Aptitude.Type.class);

        // 6가지 적성값 변환
        for (Aptitude.Type type : Aptitude.Type.values()) {

            String rankValue = formData.get(type.name());

            if (rankValue == null || rankValue.isBlank()) {

                throw new IllegalArgumentException(
                        type.name() + " 적성 등급을 선택하세요."
                );
            }

            ranks.put(
                    type,
                    Aptitude.Rank.valueOf(rankValue)
            );
        }

        // 전체 적성 일괄 저장
        aptitudeService.updateAll(
                getUserId(details),
                characterId,
                ranks
        );

        // 저장 후 동일 캐릭터 화면으로 이동
        return "redirect:/stats/" + characterId;
    }
}
