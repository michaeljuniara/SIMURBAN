package com.simurban.simurban.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login() {
        return "auth/Login";
    }

    @GetMapping("/register")
    public String register() {
        return "auth/Register";
    }
}
