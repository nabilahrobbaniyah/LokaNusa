    package com.lokanusa.backend.culture;

    import lombok.RequiredArgsConstructor;
    import org.springframework.stereotype.Controller;
    import org.springframework.ui.Model;
    import org.springframework.web.bind.annotation.*;
    import com.lokanusa.backend.vocabulary.VocabularyService;
    import com.lokanusa.backend.user.User;
    import com.lokanusa.backend.user.UserRole;
    import jakarta.servlet.http.HttpSession;
    import org.springframework.web.multipart.MultipartFile;
    import java.nio.file.Path;
    import java.nio.file.Paths;
    import java.nio.file.Files;
    import java.io.IOException;
    import java.util.UUID;
    @Controller
    @RequiredArgsConstructor
    @RequestMapping("/cultures")
    public class CultureController {

        private final CultureService cultureService;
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

                if(user != null &&
                        user.getRole() == UserRole.USER){

                    model.addAttribute(
                            "cultures",
                            cultureService.searchApproved(
                                    keyword
                            )
                    );

                }else{

                    model.addAttribute(
                            "cultures",
                            cultureService.search(
                                    keyword
                            )
                    );
                }

            }else{

                if(user != null &&
                        user.getRole() == UserRole.USER){

                    model.addAttribute(
                            "cultures",
                            cultureService.getApprovedCultures()
                    );

                }else{

                    model.addAttribute(
                            "cultures",
                            cultureService.getAll()
                    );
                }
            }

            model.addAttribute(
                    "keyword",
                    keyword
            );

            model.addAttribute(
                    "user",
                    user
            );

            return "culture/culture-list";
        }


        @GetMapping("/create")
        public String createPage(
                Model model,
                jakarta.servlet.http.HttpSession session
        ){
            User user =
                    (User) session.getAttribute("user");

            if(user == null ||
                    user.getRole() != UserRole.CONTRIBUTOR){

                return "redirect:/dashboard";
            }

            model.addAttribute(
                    "culture",
                    new Culture()
            );

            return "culture/culture-create";
        }

        @PostMapping("/create")
        public String create(
                @ModelAttribute Culture culture,
                HttpSession session,
                org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes,
                @RequestParam("image")
                MultipartFile image
        )throws IOException
        {
            if(!image.isEmpty()) {
                Files.createDirectories(
                        Paths.get("uploads")
                );
                String fileName =
                        UUID.randomUUID()
                                + "_"
                                + image.getOriginalFilename();
                Path path =
                        Paths.get(
                                "uploads",
                                fileName
                        );

                Files.copy(
                        image.getInputStream(),
                        path
                );
                culture.setImagePath(
                        "/uploads/" + fileName
                );
            }
            User user =
                    (User) session.getAttribute("user");

            cultureService.create(
                    culture,
                    user
            );
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Budaya berhasil ditambahkan dan menunggu review."
            );
            return "redirect:/cultures";

        }
        @GetMapping("/{id}/edit")
        public String editPage(
                @PathVariable Integer id,
                Model model,
                HttpSession session
        ) {

            User user =
                    (User) session.getAttribute("user");

            Culture culture =
                    cultureService.getById(id);

            if(culture.getContributor() == null ||
                    !culture.getContributor()
                            .getId()
                            .equals(user.getId())) {

                return "redirect:/dashboard";
            }
            System.out.println("STATUS = " + culture.getStatus());
            System.out.println("USER ID = " + user.getId());
            System.out.println("OWNER ID = " +
                    culture.getContributor().getId());
            if(culture.getStatus() !=
                    ContentStatus.REVISION_REQUIRED){

                return "redirect:/cultures/" + id;
            }

            model.addAttribute(
                    "culture",
                    culture
            );

            return "culture/culture-edit";
        }
        @PostMapping("/{id}/edit")
        public String edit(
                @PathVariable Integer id,
                @ModelAttribute Culture culture
        ) {

            cultureService.update(id, culture);

            return "redirect:/cultures/" + id;
        }
        @GetMapping("/{id}")
        public String detail(
                @PathVariable Integer id,
                Model model,
                HttpSession session
        ) {

            Culture culture =
                    cultureService.getById(id);

            model.addAttribute(
                    "culture",
                    culture
            );

            model.addAttribute(
                    "vocabularies",
                    vocabularyService.getByCulture(culture)
            );

            return "culture/culture-detail";
        }
        @PostMapping("/{id}/delete")
        public String delete(
                @PathVariable Integer id
        ) {

            cultureService.delete(id);

            return "redirect:/cultures";
        }
        private final VocabularyService vocabularyService;
        @GetMapping("/pending")
        public String pendingCultures(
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
                    "cultures",
                    cultureService.getPendingCultures()
            );

            return "culture/culture-pending";
        }
        @PostMapping("/{id}/approve")
        public String approve(
                @PathVariable Integer id,
                HttpSession session
        ){

            User user =
                    (User) session.getAttribute("user");

            if(user == null ||
                    user.getRole() != UserRole.EXPERT){

                return "redirect:/dashboard";
            }

            cultureService.updateStatus(
                    id,
                    ContentStatus.APPROVED
            );

            return "redirect:/cultures/pending";
        }
        @PostMapping("/{id}/reject")
        public String reject(
                @PathVariable Integer id,
                HttpSession session
        ){

            User user =
                    (User) session.getAttribute("user");

            if(user == null ||
                    user.getRole() != UserRole.EXPERT){

                return "redirect:/dashboard";
            }

            cultureService.updateStatus(
                    id,
                    ContentStatus.REJECTED
            );

            return "redirect:/cultures/pending";
        }
        @GetMapping("/{id}/revision")
        public String revisionPage(
                @PathVariable Integer id,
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
                    "culture",
                    cultureService.getById(id)
            );

            return "culture/culture-revision";
        }
        @PostMapping("/{id}/revision")
        public String revision(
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

            cultureService.requestRevision(
                    id,
                    notes
            );

            return "redirect:/cultures/pending";
        }


    }

