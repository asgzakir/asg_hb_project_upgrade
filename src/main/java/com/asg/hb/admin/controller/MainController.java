package com.asg.hb.admin.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @GetMapping("/")
    public String home() {
        return "admin/login";
    }

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }


    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        return "admin/dashboard";
    }

//    @GetMapping("/admin")
//    public String admin(Model model, Authentication authentication) {
//        model.addAttribute("username", authentication.getName());
//        return "admin";
//    }
}
