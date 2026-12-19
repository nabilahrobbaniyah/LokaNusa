package com.lokanusa.backend.config;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute
    public void addAttributes(
            HttpSession session,
            Model model
    ){

        model.addAttribute(
                "user",
                session.getAttribute("user")
        );
    }
}