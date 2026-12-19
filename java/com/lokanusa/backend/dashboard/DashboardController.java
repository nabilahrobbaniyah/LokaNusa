package com.lokanusa.backend.dashboard;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import lombok.RequiredArgsConstructor;

import com.lokanusa.backend.culture.Culture;
import com.lokanusa.backend.culture.CultureService;
import com.lokanusa.backend.culture.ContentStatus;
import com.lokanusa.backend.forum.ForumCommentRepository;
import com.lokanusa.backend.quiz.QuizAttempt;
import com.lokanusa.backend.quiz.QuizAttemptRepository;
import com.lokanusa.backend.quiz.QuizLevelRepository;
import com.lokanusa.backend.quiz.QuizStatus;
import com.lokanusa.backend.quiz.UserAchievementRepository;
import com.lokanusa.backend.user.User;
import com.lokanusa.backend.user.UserService;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final CultureService cultureService;
    private final UserService userService;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizLevelRepository quizLevelRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final ForumCommentRepository forumCommentRepository;

    @GetMapping("/dashboard")
    public String dashboard(
            HttpSession session
    ){

        User user =
                (User) session.getAttribute(
                        "user"
                );

        if(user == null){

            return "redirect:/auth/login";
        }

        switch(user.getRole()){

            case ADMIN:
                return "redirect:/dashboard/admin";

            case EXPERT:
                return "redirect:/dashboard/expert";

            case CONTRIBUTOR:
                return "redirect:/dashboard/contributor";

            default:
                return "redirect:/dashboard/user";
        }
    }

    @GetMapping("/dashboard/user")
    public String userDashboard(
            HttpSession session,
            Model model
    ){

        User user =
                (User) session.getAttribute(
                        "user"
                );

        if(user == null){

            return "redirect:/auth/login";
        }

        long materiDipelajari =
                quizAttemptRepository
                        .countDistinctQuizLevelByUser(
                                user
                        );

        long quizSelesai =
                quizAttemptRepository
                        .countByUserAndPassed(
                                user,
                                true
                        );

        long totalQuiz =
                quizLevelRepository
                        .countByStatus(
                                QuizStatus.APPROVED
                        );

        Integer totalScore =
                quizAttemptRepository
                        .sumScoreByUser(
                                user
                        );

        long achievementCount =
                userAchievementRepository
                        .countByUser(
                                user
                        );

        long commentCount =
                forumCommentRepository
                        .countByUser(
                                user
                        );

        int poinBudaya =
                (totalScore * 10)
                        + ((int) achievementCount * 20)
                        + ((int) commentCount * 5);

        List<QuizAttempt> streakAttempts =
                quizAttemptRepository
                        .findByUserAndAttemptedAtIsNotNullOrderByAttemptedAtDesc(
                                user
                        );

        int streakBelajar =
                hitungStreak(
                        streakAttempts
                );

        List<QuizAttempt> recentAttempts =
                quizAttemptRepository
                        .findTop5ByUserOrderByIdDesc(
                                user
                        );

        Culture todayCulture =
                cultureService
                        .getLatestApprovedCulture();

        int challengeTarget =
                10;

        int challengeProgress =
                challengeTarget == 0
                        ? 0
                        : (int) Math.min(
                        100,
                        (quizSelesai * 100) / challengeTarget
                );

        int challengeLeft =
                (int) Math.max(
                        0,
                        challengeTarget - quizSelesai
                );

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "materiDipelajari",
                materiDipelajari
        );

        model.addAttribute(
                "quizSelesai",
                quizSelesai
        );

        model.addAttribute(
                "totalQuiz",
                totalQuiz
        );

        model.addAttribute(
                "streakBelajar",
                streakBelajar
        );

        model.addAttribute(
                "poinBudaya",
                poinBudaya
        );

        model.addAttribute(
                "achievementCount",
                achievementCount
        );

        model.addAttribute(
                "commentCount",
                commentCount
        );

        model.addAttribute(
                "recentAttempts",
                recentAttempts
        );

        model.addAttribute(
                "todayCulture",
                todayCulture
        );

        model.addAttribute(
                "challengeTarget",
                challengeTarget
        );

        model.addAttribute(
                "challengeProgress",
                challengeProgress
        );

        model.addAttribute(
                "challengeLeft",
                challengeLeft
        );

        return "dashboard/dashboard-user";
    }

    @GetMapping("/dashboard/contributor")
    public String contributorDashboard(
            HttpSession session,
            Model model
    ){

        User user =
                (User) session.getAttribute(
                        "user"
                );

        if(user == null){

            return "redirect:/auth/login";
        }

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "totalCultures",
                cultureService.countByContributor(
                        user
                )
        );

        model.addAttribute(
                "pendingCultures",
                cultureService.countByContributorAndStatus(
                        user,
                        ContentStatus.PENDING
                )
        );

        model.addAttribute(
                "approvedCultures",
                cultureService.countByContributorAndStatus(
                        user,
                        ContentStatus.APPROVED
                )
        );

        model.addAttribute(
                "revisionCultures",
                cultureService.countByContributorAndStatus(
                        user,
                        ContentStatus.REVISION_REQUIRED
                )
        );

        return "dashboard/dashboard-contributor";
    }

    @GetMapping("/dashboard/expert")
    public String expertDashboard(
            HttpSession session,
            Model model
    ){

        User user =
                (User) session.getAttribute(
                        "user"
                );

        if(user == null){

            return "redirect:/auth/login";
        }

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "pendingReviews",
                cultureService.countByStatus(
                        ContentStatus.PENDING
                )
        );

        model.addAttribute(
                "approvedReviews",
                cultureService.countByStatus(
                        ContentStatus.APPROVED
                )
        );

        model.addAttribute(
                "rejectedReviews",
                cultureService.countByStatus(
                        ContentStatus.REJECTED
                )
        );

        return "dashboard/dashboard-expert";
    }

    @GetMapping("/dashboard/admin")
    public String adminDashboard(
            HttpSession session,
            Model model
    ){

        User user =
                (User) session.getAttribute(
                        "user"
                );

        if(user == null){

            return "redirect:/auth/login";
        }

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "totalUsers",
                userService.countUsers()
        );

        return "dashboard/dashboard-admin";
    }

    private int hitungStreak(
            List<QuizAttempt> attempts
    ){

        if(attempts == null ||
                attempts.isEmpty()){

            return 0;
        }

        Set<LocalDate> activeDates =
                attempts.stream()
                        .filter(attempt ->
                                attempt.getAttemptedAt() != null
                        )
                        .map(attempt ->
                                attempt.getAttemptedAt()
                                        .toLocalDate()
                        )
                        .collect(
                                Collectors.toSet()
                        );

        if(activeDates.isEmpty()){

            return 0;
        }

        LocalDate currentDate =
                activeDates.stream()
                        .max(LocalDate::compareTo)
                        .orElse(LocalDate.now());

        int streak =
                0;

        while(activeDates.contains(currentDate)){

            streak++;

            currentDate =
                    currentDate.minusDays(
                            1
                    );
        }

        return streak;
    }
}