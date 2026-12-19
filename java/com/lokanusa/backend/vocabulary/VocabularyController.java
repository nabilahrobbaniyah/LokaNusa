    package com.lokanusa.backend.vocabulary;

    import com.lokanusa.backend.culture.Culture;
    import com.lokanusa.backend.culture.CultureService;
    import lombok.RequiredArgsConstructor;
    import org.springframework.stereotype.Controller;
    import org.springframework.ui.Model;
    import org.springframework.web.bind.annotation.*;
    import jakarta.servlet.http.HttpSession;
    import com.lokanusa.backend.user.User;
    import org.springframework.web.multipart.MultipartFile;
    import com.lokanusa.backend.culture.ContentStatus;
    import com.lokanusa.backend.user.UserRole;

    import java.io.IOException;
    import java.nio.file.Files;
    import java.nio.file.Path;
    import java.nio.file.Paths;
    import java.util.UUID;
    import java.util.List;

    @Controller
    @RequiredArgsConstructor
    @RequestMapping("/vocabularies")
    public class VocabularyController {

        private final VocabularyService vocabularyService;
        private final CultureService cultureService;

        @GetMapping("/create/{cultureId}")
        public String createPage(
                @PathVariable Integer cultureId,
                Model model,
                HttpSession session
        ) {

            User user =
                    (User) session.getAttribute("user");

            Culture culture =
                    cultureService.getById(cultureId);

            if(culture.getContributor() == null ||
                    !culture.getContributor()
                            .getId()
                            .equals(user.getId())) {

                return "redirect:/dashboard";
            }

            model.addAttribute(
                    "cultureId",
                    cultureId
            );

            return "vocabulary/vocabulary-create";
        }

        @PostMapping("/create/{cultureId}")
        public String create(
                @PathVariable Integer cultureId,
                @ModelAttribute Vocabulary vocabulary,
                @RequestParam("audio")
                MultipartFile audio,
                HttpSession session
        ) throws IOException
        {

            User user =
                    (User) session.getAttribute("user");

            Culture culture =
                    cultureService.getById(cultureId);

            if(culture.getContributor() == null ||
                    !culture.getContributor()
                            .getId()
                            .equals(user.getId())) {

                return "redirect:/dashboard";
            }
            if(!audio.isEmpty()){

                Files.createDirectories(
                        Paths.get("uploads/audio")
                );

                String fileName =
                        UUID.randomUUID()
                                + "_"
                                + audio.getOriginalFilename();

                Path path =
                        Paths.get(
                                "uploads/audio",
                                fileName
                        );

                Files.copy(
                        audio.getInputStream(),
                        path
                );

                vocabulary.setAudioPath(
                        "/uploads/audio/" + fileName
                );
            }
            vocabulary.setCulture(culture);

            vocabularyService.save(vocabulary);

            return "redirect:/cultures/" + cultureId;
        }
        @GetMapping
        public String list(
                @RequestParam(required = false)
                String keyword,
                Model model,
                HttpSession session
        ){

            User user =
                    (User) session.getAttribute("user");

            if(keyword != null &&
                    !keyword.isBlank()){

                model.addAttribute(
                        "vocabularies",
                        vocabularyService.search(keyword)
                );

            } else {

                model.addAttribute(
                        "vocabularies",
                        vocabularyService.getAll()
                );
            }

            model.addAttribute(
                    "keyword",
                    keyword
            );

            model.addAttribute(
                    "user",
                    user
            );

            return "vocabulary/vocabulary-list";
        }

        @GetMapping("/create")
        public String createGeneralPage(
                Model model,
                HttpSession session
        ){

            User user =
                    (User) session.getAttribute("user");

            if(user == null){

                return "redirect:/auth/login";
            }

            if(user.getRole() != UserRole.EXPERT &&
                    user.getRole() != UserRole.CONTRIBUTOR){

                return "redirect:/dashboard";
            }

            List<Culture> cultures;

            if(user.getRole() == UserRole.EXPERT){

                cultures =
                        cultureService.getAll();

            } else {

                cultures =
                        cultureService.getByContributor(
                                user
                        );
            }

            model.addAttribute(
                    "cultures",
                    cultures
            );

            model.addAttribute(
                    "user",
                    user
            );

            return "vocabulary/vocabulary-create";
        }

        @PostMapping("/create")
        public String createGeneral(
                @RequestParam Integer cultureId,
                @ModelAttribute Vocabulary vocabulary,
                @RequestParam("audio")
                MultipartFile audio,
                HttpSession session
        ) throws IOException {

            User user =
                    (User) session.getAttribute("user");

            if(user == null){

                return "redirect:/auth/login";
            }

            Culture culture =
                    cultureService.getById(cultureId);

            boolean isContributorOwner =
                    culture.getContributor() != null
                            && culture.getContributor()
                            .getId()
                            .equals(user.getId());

            boolean isExpert =
                    user.getRole() == UserRole.EXPERT;

            if(!isContributorOwner && !isExpert){

                return "redirect:/dashboard";
            }

            if(!audio.isEmpty()){

                Files.createDirectories(
                        Paths.get("uploads/audio")
                );

                String fileName =
                        UUID.randomUUID()
                                + "_"
                                + audio.getOriginalFilename();

                Path path =
                        Paths.get(
                                "uploads/audio",
                                fileName
                        );

                Files.copy(
                        audio.getInputStream(),
                        path
                );

                vocabulary.setAudioPath(
                        "/uploads/audio/" + fileName
                );
            }

            vocabulary.setCulture(
                    culture
            );

            vocabularyService.save(
                    vocabulary
            );

            return "redirect:/vocabularies";
        }

        @GetMapping("/{id}")
        public String detail(
                @PathVariable Integer id,
                Model model,
                HttpSession session
        ) {

            User user =
                    (User) session.getAttribute("user");

            Vocabulary vocabulary =
                    vocabularyService.getById(id);

            if (vocabulary == null) {
                return "redirect:/vocabularies";
            }

            model.addAttribute(
                    "vocabulary",
                    vocabulary
            );

            model.addAttribute(
                    "user",
                    user
            );

            return "vocabulary/vocabulary-detail";
        }

        @GetMapping("/{id}/edit")
        public String editPage(
                @PathVariable Integer id,
                Model model,
                HttpSession session
        ){

            User user =
                    (User) session.getAttribute("user");

            Vocabulary vocabulary =
                    vocabularyService.getById(id);

            Culture culture =
                    vocabulary.getCulture();

            if(culture.getStatus() ==
                    ContentStatus.APPROVED){

                return "redirect:/vocabularies/" + id;
            }

            if(culture.getContributor() == null ||
                    !culture.getContributor()
                            .getId()
                            .equals(user.getId())){

                return "redirect:/dashboard";
            }

            model.addAttribute(
                    "vocabulary",
                    vocabulary
            );

            return "vocabulary/vocabulary-edit";
        }
        @PostMapping("/{id}/edit")
        public String edit(
                @PathVariable Integer id,
                @ModelAttribute Vocabulary vocabulary,
                HttpSession session
        ){

            User user =
                    (User) session.getAttribute("user");

            Vocabulary existingVocabulary =
                    vocabularyService.getById(id);

            Culture culture =
                    existingVocabulary.getCulture();


            if(culture.getStatus() ==
                    ContentStatus.APPROVED){

                return "redirect:/vocabularies/" + id;
            }

            if(culture.getContributor() == null ||
                    !culture.getContributor()
                            .getId()
                            .equals(user.getId())){

                return "redirect:/dashboard";
            }

            vocabularyService.update(
                    id,
                    vocabulary
            );

            return "redirect:/vocabularies/" + id;
        }
        @PostMapping("/{id}/delete")
        public String delete(
                @PathVariable Integer id,
                HttpSession session
        ){

            User user =
                    (User) session.getAttribute("user");

            Vocabulary vocabulary =
                    vocabularyService.getById(id);

            Culture culture =
                    vocabulary.getCulture();


            if(culture.getStatus() ==
                    ContentStatus.APPROVED){

                return "redirect:/vocabularies/" + id;
            }



            if(culture.getContributor() == null ||
                    !culture.getContributor()
                            .getId()
                            .equals(user.getId())){

                return "redirect:/dashboard";
            }

            Integer cultureId =
                    culture.getId();

            vocabularyService.delete(id);

            return "redirect:/cultures/" + cultureId;
        }
    }