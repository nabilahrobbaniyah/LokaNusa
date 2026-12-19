package com.lokanusa.backend;

import com.lokanusa.backend.user.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(
            HttpSession session
    ){

        User user =
                (User) session.getAttribute(
                        "user"
                );

        if(user != null){

            return "redirect:/dashboard";
        }

        return "redirect:/auth/login";
    }
}