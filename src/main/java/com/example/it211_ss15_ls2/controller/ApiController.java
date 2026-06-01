package com.example.it211_ss15_ls2.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    @PostMapping("/auth/register")
    public String register() {
        return "Register API - Public";
    }

    @PostMapping("/auth/login")
    public String login() {
        return "Login API - Public";
    }

    @GetMapping("/customers")
    public String getCustomers() {
        return "Customer service data - Authentication required";
    }

    @PostMapping("/tickets")
    public String createTicket() {
        return "Create support ticket - Authentication required";
    }
}