package com.springboot.controller;

import com.springboot.repository.UserRepository;
import com.springboot.service.CharacterService;
import com.springboot.service.ProgressService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/progress")
public class ProgressController {

    private final ProgressService progressService;
    private final CharacterService characterService;
    private final UserRepository userRepository;

    public ProgressController(
            ProgressService progressService,
            CharacterService characterService,
            UserRepository userRepository
    ) {
        this.progressService = progressService;
        this.characterService = characterService;
        this.userRepository = userRepository;
    }

    @GetMapping("/{characterId}")
    public String progress(
            @PathVariable Long characterId,
            @AuthenticationPrincipal UserDetails details,
            Model model
    ) {
        Long userId = userRepository
                .findByUsername(details.getUsername())
                .orElseThrow()
                .getId();

        characterService.getOwnedCharacter(userId, characterId);

        model.addAttribute(
                "progress",
                progressService.calculate(characterId)
        );

        return "pages/progress";
    }
	
}
