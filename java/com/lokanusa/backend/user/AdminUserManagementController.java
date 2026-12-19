package com.lokanusa.backend.user;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/users")
public class AdminUserManagementController {

    private final UserService userService;

    @GetMapping
    public String list(
            HttpSession session,
            Model model
    ) {

        User admin =
                (User) session.getAttribute("user");

        if (admin == null || admin.getRole() != UserRole.ADMIN) {
            return "redirect:/dashboard";
        }

        model.addAttribute("user", admin);
        model.addAttribute("users", userService.findAllUsers());

        return "admin/admin-user-list";
    }

    @PostMapping("/{id}/block")
    public String block(
            @PathVariable Integer id,
            HttpSession session
    ) {

        User admin =
                (User) session.getAttribute("user");

        if (admin == null || admin.getRole() != UserRole.ADMIN) {
            return "redirect:/dashboard";
        }

        userService.blockUser(id);

        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/unblock")
    public String unblock(
            @PathVariable Integer id,
            HttpSession session
    ) {

        User admin =
                (User) session.getAttribute("user");

        if (admin == null || admin.getRole() != UserRole.ADMIN) {
            return "redirect:/dashboard";
        }

        userService.unblockUser(id);

        return "redirect:/admin/users";
    }
}