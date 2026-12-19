package com.cdac.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.cdac.service.AuthService;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class LogoutController {

    private final AuthService authService;

    @PostMapping("/logout")
    public String logout(HttpServletResponse response) {
        authService.clearJwtCookie(response);
        SecurityContextHolder.clearContext();
        return "redirect:/login?logout";
    }

    @GetMapping("/logout")
    public String logoutGet(HttpServletResponse response) {
        return logout(response);
    }
}
