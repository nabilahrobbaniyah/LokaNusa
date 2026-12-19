package com.lokanusa.backend.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.lokanusa.backend.user.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;

@Controller
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @GetMapping("/register")
    public String registerPage(){
        return "register/register";
    }

    @PostMapping("/register")
    public String register(RegisterRequest request){

        authService.register(request);

        return "redirect:/auth/login";
    }
    @GetMapping("/login")
    public String loginPage() {
        return "login/login";
    }

    @PostMapping("/login")
    public String login(
            LoginRequest request,
            jakarta.servlet.http.HttpSession session
    ) {

        boolean success =
                authService.login(request);

        if(success){

            User user =
                    authService.findByEmail(
                            request.getEmail()
                    );

            session.setAttribute(
                    "user",
                    user
            );
            return "redirect:/dashboard";
        }

        return "redirect:/auth/login";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String resetPassword(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model
    ) {

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Password dan konfirmasi password tidak sama.");
            return "forgot-password/forgot-password";
        }

        boolean success = authService.resetPassword(email, password);

        if (!success) {
            model.addAttribute("error", "Email tidak ditemukan.");
            return "forgot-password/forgot-password";
        }

        model.addAttribute("success", "Password berhasil diubah. Silakan login dengan password baru.");

        return "redirect:/auth/login?resetSuccess";
    }

    @GetMapping("/logout")
    public String logout(
            HttpSession session
    ){

        session.invalidate();

        return "redirect:/auth/login";
    }
}