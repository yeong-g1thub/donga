
package com.springboot.controller;

import com.springboot.entity.User;
import com.springboot.repository.UserRepository;
import com.springboot.service.CharacterService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
public class ProfileController {

    private final UserRepository userRepository;
    private final CharacterService characterService;

    @Value("${app.upload.profile-dir:uploads/profile}")
    private String uploadDir;

    // 생성자
    public ProfileController(
            UserRepository userRepository,
            CharacterService characterService
    ) {
        this.userRepository = userRepository;
        this.characterService = characterService;
    }

    // 현재 로그인한 회원 조회
    private User getUser(UserDetails details) {

        return userRepository
                .findByUsername(details.getUsername())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "회원을 찾을 수 없습니다."
                        )
                );
    }

    // 마이페이지 화면
    @GetMapping("/mypage")
    public String mypage(
            @AuthenticationPrincipal UserDetails details,
            Model model
    ) {

        User user = getUser(details);

        model.addAttribute("user", user);

        model.addAttribute(
                "characters",
                characterService.findAll(user.getId())
        );

        return "mypage";
    }

    // 프로필 저장
    @PostMapping("/mypage")
    public String updateProfile(
            @AuthenticationPrincipal UserDetails details,

            @RequestParam("profileName")
            String profileName,

            @RequestParam("bio")
            String bio,

            @RequestParam(
                    value = "profileImage",
                    required = false
            )
            MultipartFile profileImage
    ) throws IOException {

        User user = getUser(details);

        // 이름과 소개 입력값 확인
        if (profileName == null || profileName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "이름을 입력해 주세요."
            );
        }

        if (profileName.length() > 50 || bio.length() > 200) {
            throw new IllegalArgumentException(
                    "입력 글자 수를 확인해 주세요."
            );
        }

        user.updateProfile(
                profileName.trim(),
                bio.trim()
        );

        // 사진이 새로 선택된 경우에만 업로드
        if (profileImage != null && !profileImage.isEmpty()) {

            // 파일 크기 확인
            if (profileImage.getSize() > 5 * 1024 * 1024) {
                throw new IllegalArgumentException(
                        "사진은 5MB 이하만 업로드할 수 있습니다."
                );
            }

            // 이미지 형식 확인
            String contentType = profileImage.getContentType();

            String extension;

            if ("image/jpeg".equals(contentType)) {
                extension = ".jpg";
            } else if ("image/png".equals(contentType)) {
                extension = ".png";
            } else if ("image/webp".equals(contentType)) {
                extension = ".webp";
            } else {
                throw new IllegalArgumentException(
                        "JPG, PNG, WEBP 파일만 업로드할 수 있습니다."
                );
            }

            // 저장 폴더 생성
            Path directory = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(directory);

            // 기존 사진 파일명
            String oldImage = user.getProfileImage();

            // 새 파일명 생성
            String newFileName = UUID.randomUUID() + extension;

            Path destination = directory.resolve(newFileName);

            // 사진 저장
            Files.copy(
                    profileImage.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            // DB에 새 사진 파일명 저장
            user.updateProfileImage(newFileName);

            // 새 사진 저장 후 기존 사진 삭제
            if (oldImage != null && !oldImage.isBlank()) {

                Path oldPath = directory.resolve(oldImage).normalize();

                if (oldPath.startsWith(directory)) {
                    Files.deleteIfExists(oldPath);
                }
            }
        }

        userRepository.save(user);

        return "redirect:/mypage?updated";
    }

    // 현재 프로필 사진 표시
    @GetMapping("/mypage/profile-image")
    @ResponseBody
    public ResponseEntity<Resource> showProfileImage(
            @AuthenticationPrincipal UserDetails details
    ) throws IOException {

        User user = getUser(details);

        if (user.getProfileImage() == null) {
            return ResponseEntity.notFound().build();
        }

        Path directory = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path path = directory
                .resolve(user.getProfileImage())
                .normalize();

        // 경로 접근 제한 및 파일 존재 확인
        if (!path.startsWith(directory) || !Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(path);

        MediaType mediaType = contentType != null
                ? MediaType.parseMediaType(contentType)
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(new FileSystemResource(path));
    }

    // 현재 프로필 사진 다운로드
    @GetMapping("/mypage/profile-image/download")
    @ResponseBody
    public ResponseEntity<Resource> downloadProfileImage(
            @AuthenticationPrincipal UserDetails details
    ) throws IOException {

        User user = getUser(details);

        if (user.getProfileImage() == null) {
            return ResponseEntity.notFound().build();
        }

        Path directory = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path path = directory
                .resolve(user.getProfileImage())
                .normalize();

        if (!path.startsWith(directory) || !Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(path);

        MediaType mediaType = contentType != null
                ? MediaType.parseMediaType(contentType)
                : MediaType.APPLICATION_OCTET_STREAM;

        String extension = getExtension(user.getProfileImage());

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(
                                        "profile-image" + extension,
                                        StandardCharsets.UTF_8
                                )
                                .build()
                                .toString()
                )
                .body(new FileSystemResource(path));
    }

    // 파일 확장자 추출
    private String getExtension(String filename) {

        int index = filename.lastIndexOf('.');

        if (index >= 0) {
            return filename.substring(index);
        }

        return ".jpg";
    }
}
