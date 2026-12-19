package com.lokanusa.backend.config;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

@Controller
public class ErrorPageController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model){
        Object exObj = request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        Throwable ex = null;
        if(exObj instanceof Throwable) ex = (Throwable) exObj;

        String message = (String) request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        if(message == null && ex != null) message = ex.getMessage();

        model.addAttribute("errorMessage", message == null ? "Unexpected error" : message);
        model.addAttribute("timestamp", LocalDateTime.now());

        if(ex != null){
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            model.addAttribute("stackTrace", sw.toString());
        } else {
            model.addAttribute("stackTrace", "");
        }

        return "error/error";
    }
}

