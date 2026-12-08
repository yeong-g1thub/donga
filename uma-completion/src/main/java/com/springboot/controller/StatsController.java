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

    private Long getUserId(UserDetails details) {
        return userRepository
                .findByUsername(details.getUsername())
                .orElseThrow()
                .getId();
    }

    @GetMapping("/{characterId}")
    public String stats(
            @PathVariable Long characterId,
            @AuthenticationPrincipal UserDetails details,
            Model model
    ) {
        characterService.getOwnedCharacter(
                getUserId(details),
                characterId
        );

        model.addAttribute("characterId", characterId);

        model.addAttribute(
                "aptitudes",
                aptitudeService.findAll(characterId)
        );

        return "pages/stats";
    }

    @PostMapping("/{characterId}")
    public String update(
            @PathVariable Long characterId,
            @RequestParam Aptitude.Type type,
            @RequestParam Aptitude.Rank rank,
            @AuthenticationPrincipal UserDetails details
    ) {
        aptitudeService.update(
                getUserId(details),
                characterId,
                type,
                rank
        );

        return "redirect:/stats/" + characterId;
    }
    
}
