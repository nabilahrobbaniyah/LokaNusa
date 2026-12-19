package com.lokanusa.backend.user;

import com.lokanusa.backend.auth.AuthService;
import com.lokanusa.backend.auth.RegisterRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/users")
public class AdminUserController {

    private final AuthService authService;

    @GetMapping("/create")
    public String createPage(
            HttpSession session,
            Model model
    ) {

        User user =
                (User) session.getAttribute("user");

        if (user == null || user.getRole() != UserRole.ADMIN) {
            return "redirect:/dashboard";
        }

        model.addAttribute("user", user);
        model.addAttribute("request", new RegisterRequest());

        return "admin/admin-user-create";
    }

    @PostMapping("/create")
    public String create(
            @ModelAttribute RegisterRequest request,
            @RequestParam UserRole role,
            HttpSession session
    ) {

        User user =
                (User) session.getAttribute("user");

        if (user == null || user.getRole() != UserRole.ADMIN) {
            return "redirect:/dashboard";
        }

        authService.createStaff(
                request,
                role
        );

        return "redirect:/admin/users/create";
    }
}