package com.springboot.controller;

import com.springboot.entity.Character;
import com.springboot.entity.User;
import com.springboot.repository.UserRepository;
import com.springboot.service.CharacterService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/characters")

public class CharacterController {

    private final CharacterService characterService;
    private final UserRepository userRepository;

    public CharacterController(
            CharacterService characterService,
            UserRepository userRepository
    ) {
        this.characterService = characterService;
        this.userRepository = userRepository;
    }

    private Long getUserId(UserDetails userDetails) {
        return userRepository
                .findByUsername(userDetails.getUsername())
                .orElseThrow()
                .getId();
    }

    @GetMapping
    public String list(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model
    ) {
        Long userId = getUserId(userDetails);

        model.addAttribute(
                "characters",
                characterService.findAll(userId)
        );

        return "pages/mypage";
    }

    @PostMapping
    public String create(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String name
    ) {
        characterService.create(
                getUserId(userDetails),
                name
        );

        return "redirect:/characters";
    }

    @PostMapping("/{id}/delete")
    public String delete(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id
    ) {
        characterService.delete(
                getUserId(userDetails),
                id
        );

        return "redirect:/characters";
    }
    
}
