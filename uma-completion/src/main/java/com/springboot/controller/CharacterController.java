
package com.springboot.controller;

import com.springboot.entity.Character;
import com.springboot.repository.UserRepository;
import com.springboot.service.CharacterService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    // 현재 로그인한 회원의 ID 조회
    private Long getUserId(UserDetails userDetails) {

        return userRepository
                .findByUsername(userDetails.getUsername())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "회원을 찾을 수 없습니다."
                        )
                )
                .getId();
    }

    // 캐릭터 목록 표시
    @GetMapping
    public String list(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model
    ) {

        Long userId = getUserId(userDetails);

        List<Character> characters =
                characterService.findAll(userId);

        model.addAttribute("characters", characters);

        return "character-list";
    }

    // 캐릭터 등록
    @PostMapping
    public String create(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("name") String name
    ) {

        characterService.create(
                getUserId(userDetails),
                name
        );

        return "redirect:/mypage";
    }

    // 캐릭터 삭제
    @PostMapping("/{id}/delete")
    public String delete(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable("id") Long id
    ) {

        characterService.delete(
                getUserId(userDetails),
                id
        );

        return "redirect:/mypage";
    }
}
