package com.lokanusa.backend.user;

import com.lokanusa.backend.forum.ForumCommentRepository;
import com.lokanusa.backend.quiz.QuizAttemptRepository;
import com.lokanusa.backend.quiz.UserAchievementRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final ForumCommentRepository forumCommentRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/profile")
    public String profile(
            HttpSession session,
            Model model
    ) {

        User sessionUser =
                (User) session.getAttribute("user");

        if (sessionUser == null) {

            return "redirect:/auth/login";
        }

        User user =
                userRepository.findById(sessionUser.getId())
                        .orElse(sessionUser);

        session.setAttribute(
                "user",
                user
        );

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "achievements",
                userAchievementRepository.findByUser(user)
        );

        model.addAttribute(
                "achievementCount",
                userAchievementRepository.countByUser(user)
        );

        model.addAttribute(
                "quizDoneCount",
                quizAttemptRepository.countByUserAndPassed(
                        user,
                        true
                )
        );

        model.addAttribute(
                "commentCount",
                forumCommentRepository.countByUser(user)
        );

        model.addAttribute(
                "recentAttempts",
                quizAttemptRepository.findTop5ByUserOrderByIdDesc(user)
        );

        model.addAttribute(
                "recentComments",
                forumCommentRepository.findTop5ByUserOrderByCreatedAtDesc(user)
        );

        return "profile/profile";
    }

    @PostMapping("/profile/upload")
    public String uploadProfilePicture(
            @RequestParam("image") MultipartFile image,
            HttpSession session
    ) throws Exception {

        User user =
                (User) session.getAttribute("user");

        if (user == null) {

            return "redirect:/auth/login";
        }

        if (image.isEmpty()) {

            return "redirect:/profile";
        }

        Files.createDirectories(
                Paths.get(
                        "uploads",
                        "profiles"
                )
        );

        String fileName =
                UUID.randomUUID()
                        + "-"
                        + image.getOriginalFilename();

        Path path =
                Paths.get(
                        "uploads",
                        "profiles",
                        fileName
                );

        Files.copy(
                image.getInputStream(),
                path
        );

        user.setProfilePicture(fileName);

        userRepository.save(user);

        session.setAttribute(
                "user",
                user
        );

        return "redirect:/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String bio,
            HttpSession session
    ) {

        User user =
                (User) session.getAttribute("user");

        if (user == null) {

            return "redirect:/auth/login";
        }

        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setBio(bio);

        userRepository.save(user);

        session.setAttribute(
                "user",
                user
        );

        return "redirect:/profile";
    }

    @GetMapping("/profile/change-password")
    public String changePasswordPage(
            HttpSession session,
            Model model
    ) {

        User user =
                (User) session.getAttribute("user");

        if (user == null) {

            return "redirect:/auth/login";
        }

        model.addAttribute(
                "user",
                user
        );

        return "profile/change-password";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            HttpSession session,
            Model model
    ) {

        User user =
                (User) session.getAttribute("user");

        if (user == null) {

            return "redirect:/auth/login";
        }

        if (!passwordEncoder.matches(
                oldPassword,
                user.getPasswordHash()
        )) {

            model.addAttribute(
                    "user",
                    user
            );

            model.addAttribute(
                    "error",
                    "Password lama salah."
            );

            return "profile/change-password";
        }

        if (!newPassword.equals(confirmPassword)) {

            model.addAttribute(
                    "user",
                    user
            );

            model.addAttribute(
                    "error",
                    "Password baru dan konfirmasi tidak sama."
            );

            return "profile/change-password";
        }

        user.setPasswordHash(
                passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        session.setAttribute(
                "user",
                user
        );

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "success",
                "Password berhasil diubah."
        );

        return "profile/change-password";
    }
}