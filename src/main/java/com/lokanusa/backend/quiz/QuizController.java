package com.lokanusa.backend.quiz;

import com.lokanusa.backend.user.User;
import com.lokanusa.backend.user.UserRole;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/quiz")
public class QuizController {
    private final QuizLevelService quizLevelService;
    private final QuizQuestionService quizQuestionService;
    private final QuizCategoryService quizCategoryService;
    private final QuizAttemptService quizAttemptService;
    private final QuizLevelRepository quizLevelRepository;
    private final AchievementService achievementService;


    @GetMapping
    public String list(
            Model model,
            HttpSession session
    ){
        User user =
                (User) session.getAttribute("user");

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "categories",
                quizCategoryService.getAll()
        );

        return "quiz/quiz-level-list";
    }

    @GetMapping("/levels/create")
    public String createLevelPage(
            HttpSession session,
            Model model
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.CONTRIBUTOR){

            return "redirect:/dashboard";
        }

        model.addAttribute(
                "quizLevel",
                new QuizLevel()
        );

        model.addAttribute(
                "categories",
                quizCategoryService.getAll()
        );

        return "quiz/quiz-level-create";
    }

    @PostMapping("/levels/create")
    public String createLevel(
            @ModelAttribute QuizLevel quizLevel,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.CONTRIBUTOR){

            return "redirect:/dashboard";
        }

        quizLevelService.save(
                quizLevel,
                user
        );

        return "redirect:/quiz";
    }


    @GetMapping("/levels/{id}")
    public String levelDetail(
            @PathVariable Integer id,
            Model model,
            HttpSession session
    ){

        QuizLevel level =
                quizLevelService.getById(id);

        model.addAttribute(
                "level",
                level
        );

        model.addAttribute(
                "questions",
                quizQuestionService.getByLevel(level)
        );

        model.addAttribute(
                "user",
                session.getAttribute("user")
        );

        return "quiz/quiz-question-list";
    }
    @GetMapping("/levels/{id}/questions/create")
    public String createQuestionPage(
            @PathVariable Integer id,
            Model model,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.CONTRIBUTOR){

            return "redirect:/dashboard";
        }

        QuizLevel level =
                quizLevelService.getById(id);

        if(level.getStatus() ==
                QuizStatus.APPROVED_EXPERT
                ||
                level.getStatus() ==
                        QuizStatus.APPROVED){

            return "redirect:/quiz/levels/"
                    + id
                    + "/detail";
        }
        if(!level.getContributor()
                .getId()
                .equals(user.getId())){

            return "redirect:/quiz";
        }

        model.addAttribute(
                "level",
                level
        );

        return "quiz/quiz-question-create";
    }
    @PostMapping("/levels/{id}/questions/create")
    public String createQuestion(
            @PathVariable Integer id,
            @ModelAttribute QuizQuestion question,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.CONTRIBUTOR){

            return "redirect:/dashboard";
        }

        QuizLevel level =
                quizLevelService.getById(id);

        if(level.getStatus() ==
                QuizStatus.APPROVED_EXPERT
                ||
                level.getStatus() ==
                        QuizStatus.APPROVED){

            return "redirect:/quiz/levels/"
                    + id
                    + "/detail";
        }
        if(!level.getContributor()
                .getId()
                .equals(user.getId())){

            return "redirect:/quiz";
        }

        question.setId(null);

        question.setQuizLevel(
                level
        );

        quizQuestionService.save(
                question
        );

        return "redirect:/quiz/levels/" + id + "/detail";
    }
    @GetMapping("/pending")
    public String pendingQuiz(
            Model model,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.EXPERT){

            return "redirect:/dashboard";
        }

        model.addAttribute(
                "levels",
                quizLevelService.getPendingLevels()
        );

        return "quiz/quiz-pending";
    }
    @PostMapping("/{id}/approve")
    public String approveQuiz(
            @PathVariable Integer id,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.EXPERT){

            return "redirect:/dashboard";
        }

        quizLevelService.updateStatus(
                id,
                QuizStatus.APPROVED_EXPERT
        );

        return "redirect:/quiz/pending";
    }
    @PostMapping("/{id}/reject")
    public String rejectQuiz(
            @PathVariable Integer id,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.EXPERT){

            return "redirect:/dashboard";
        }

        quizLevelService.updateStatus(
                id,
                QuizStatus.REJECTED
        );

        return "redirect:/quiz/pending";
    }
    @PostMapping("/{id}/revision")
    public String revisionQuiz(
            @PathVariable Integer id,
            @RequestParam String notes,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.EXPERT){

            return "redirect:/dashboard";
        }

        quizLevelService.requestRevision(
                id,
                notes
        );

        return "redirect:/quiz/pending";
    }
    @GetMapping("/levels/{id}/detail")
    public String quizDetail(
            @PathVariable Integer id,
            Model model,
            HttpSession session
    ){

        QuizLevel level =
                quizLevelService.getById(id);

        model.addAttribute(
                "level",
                level
        );

        model.addAttribute(
                "questions",
                quizQuestionService.getByLevel(level)
        );

        model.addAttribute(
                "user",
                session.getAttribute("user")
        );

        return "quiz/quiz-level-detail";
    }
    @GetMapping("/levels/{id}/learn")
    public String learn(
            @PathVariable Integer id,
            Model model,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        QuizLevel level =
                quizLevelService.getById(id);

        if(user != null
                && user.getRole() == UserRole.USER
                && !quizAttemptService.isUnlocked(
                user,
                level
        )){

            return "redirect:/quiz";
        }

        if(user != null &&
                user.getRole() == UserRole.USER){

            if(level.getStatus() !=
                    QuizStatus.APPROVED){

                return "redirect:/quiz";
            }
        }

        model.addAttribute(
                "level",
                level
        );

        return "quiz/quiz-learn";
    }

    @GetMapping("/levels/{id}/play")
    public String playQuiz(
            @PathVariable Integer id,
            Model model,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null){

            return "redirect:/auth/login";
        }

        QuizLevel level =
                quizLevelService.getById(id);

        if(user.getRole() == UserRole.USER
                && !quizAttemptService.isUnlocked(
                user,
                level
        )){

            return "redirect:/quiz";
        }

        if(level.getStatus() !=
                QuizStatus.APPROVED){

            return "redirect:/quiz";
        }

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "level",
                level
        );

        model.addAttribute(
                "questions",
                quizQuestionService.getByLevel(level)
        );

        return "quiz/quiz-play";
    }

    @PostMapping("/levels/{id}/submit")
    public String submitQuiz(
            @PathVariable Integer id,
            @RequestParam Map<String,String> answers,
            HttpSession session,
            Model model
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.USER){

            return "redirect:/quiz";
        }

        QuizLevel level =
                quizLevelService.getById(id);

        List<QuizQuestion> questions =
                quizQuestionService.getByLevel(level);

        int score = 0;

        for(QuizQuestion question : questions){

            String answer =
                    answers.get(
                            "question_" +
                                    question.getId()
                    );

            if(answer != null &&
                    answer.equals(
                            question.getCorrectAnswer()
                    )){

                score++;
            }
        }

        double percentage =
                ((double) score /
                        questions.size()) * 100;

        boolean passed =
                percentage >= 70;

        QuizAttempt attempt =
                QuizAttempt.builder()
                        .user(user)
                        .quizLevel(level)
                        .score(score)
                        .totalQuestions(
                                questions.size()
                        )
                        .passed(
                                passed
                        )
                        .attemptedAt(
                                LocalDateTime.now()
                        )
                        .build();

        quizAttemptService.save(
                attempt
        );

        achievementService.checkAchievements(
                user
        );

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "level",
                level
        );

        model.addAttribute(
                "score",
                score
        );

        model.addAttribute(
                "total",
                questions.size()
        );

        model.addAttribute(
                "percentage",
                Math.round(percentage)
        );

        model.addAttribute(
                "passed",
                passed
        );

        return "quiz/quiz-result";
    }

    @GetMapping("/history")
    public String history(
            HttpSession session,
            Model model
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null){

            return "redirect:/auth/login";
        }

        List<QuizAttempt> attempts =
                quizAttemptService.getByUser(user);

        int totalScore =
                attempts.stream()
                        .mapToInt(attempt ->
                                attempt.getScore() != null
                                        ? attempt.getScore()
                                        : 0
                        )
                        .sum();

        int totalQuestions =
                attempts.stream()
                        .mapToInt(attempt ->
                                attempt.getTotalQuestions() != null
                                        ? attempt.getTotalQuestions()
                                        : 0
                        )
                        .sum();

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "attempts",
                attempts
        );

        model.addAttribute(
                "totalScore",
                totalScore
        );

        model.addAttribute(
                "totalQuestions",
                totalQuestions
        );

        return "quiz/quiz-history";
    }

    @PostMapping("/{id}/final-approve")
    public String finalApprove(
            @PathVariable Integer id,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.ADMIN){

            return "redirect:/dashboard";
        }

        quizLevelService.updateStatus(
                id,
                QuizStatus.APPROVED
        );

        return "redirect:/quiz/admin/pending";
    }
    @GetMapping("/admin/pending")
    public String pendingAdminQuiz(
            Model model,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.ADMIN){

            return "redirect:/dashboard";
        }

        model.addAttribute(
                "levels",
                quizLevelRepository.findByStatus(
                        QuizStatus.APPROVED_EXPERT
                )
        );

        return "quiz/quiz-admin-pending";
    }
    @GetMapping("/levels/{id}/edit")
    public String editQuizPage(
            @PathVariable Integer id,
            Model model,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.CONTRIBUTOR){

            return "redirect:/dashboard";
        }

        QuizLevel level =
                quizLevelService.getById(id);
        if(level.getStatus() ==
                QuizStatus.APPROVED_EXPERT
                ||
                level.getStatus() ==
                        QuizStatus.APPROVED){

            return "redirect:/quiz/levels/"
                    + id
                    + "/detail";
        }
        if(!level.getContributor()
                .getId()
                .equals(user.getId())){

            return "redirect:/quiz";
        }

        model.addAttribute(
                "quizLevel",
                level
        );

        model.addAttribute(
                "categories",
                quizCategoryService.getAll()
        );

        return "quiz/quiz-level-edit";
    }
    @PostMapping("/levels/{id}/edit")
    public String editQuiz(
            @PathVariable Integer id,
            @ModelAttribute QuizLevel quizLevel,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.CONTRIBUTOR){

            return "redirect:/dashboard";
        }

        QuizLevel level =
                quizLevelService.getById(id);
        if(level.getStatus() ==
                QuizStatus.APPROVED_EXPERT
                ||
                level.getStatus() ==
                        QuizStatus.APPROVED){

            return "redirect:/quiz/levels/"
                    + id
                    + "/detail";
        }
        if(!level.getContributor()
                .getId()
                .equals(user.getId())){

            return "redirect:/quiz";
        }

        quizLevelService.update(
                id,
                quizLevel
        );

        return "redirect:/quiz/levels/" + id + "/detail";
    }
    @GetMapping("/questions/{questionId}/edit")
    public String editQuestionPage(
            @PathVariable Integer questionId,
            Model model,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.CONTRIBUTOR){

            return "redirect:/dashboard";
        }

        QuizQuestion question =
                quizQuestionService.getById(
                        questionId
                );

        QuizLevel level =
                question.getQuizLevel();

        if(!level.getContributor()
                .getId()
                .equals(user.getId())){

            return "redirect:/quiz";
        }

        model.addAttribute(
                "question",
                question
        );

        return "quiz/quiz-question-edit";
    }
    @PostMapping("/questions/{questionId}/edit")
    public String editQuestion(
            @PathVariable Integer questionId,
            @ModelAttribute QuizQuestion question,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.CONTRIBUTOR){

            return "redirect:/dashboard";
        }

        QuizQuestion existingQuestion =
                quizQuestionService.getById(
                        questionId
                );

        QuizLevel level =
                existingQuestion.getQuizLevel();

        if(!level.getContributor()
                .getId()
                .equals(user.getId())){

            return "redirect:/quiz";
        }

        quizQuestionService.update(
                questionId,
                question
        );

        return "redirect:/quiz/levels/"
                + level.getId()
                + "/detail";
    }
    @PostMapping("/questions/{questionId}/delete")
    public String deleteQuestion(
            @PathVariable Integer questionId,
            HttpSession session
    ){

        User user =
                (User) session.getAttribute("user");

        if(user == null ||
                user.getRole() != UserRole.CONTRIBUTOR){

            return "redirect:/dashboard";
        }

        QuizQuestion question =
                quizQuestionService.getById(
                        questionId
                );

        QuizLevel level =
                question.getQuizLevel();

        if(!level.getContributor()
                .getId()
                .equals(user.getId())){

            return "redirect:/quiz";
        }

        if(level.getStatus() ==
                QuizStatus.APPROVED_EXPERT
                ||
                level.getStatus() ==
                        QuizStatus.APPROVED){

            return "redirect:/quiz/levels/"
                    + level.getId()
                    + "/detail";
        }

        quizQuestionService.delete(
                questionId
        );

        return "redirect:/quiz/levels/"
                + level.getId()
                + "/detail";
    }


}
