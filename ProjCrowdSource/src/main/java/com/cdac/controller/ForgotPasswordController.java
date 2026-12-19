package com.cdac.controller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.cdac.service.EmailService;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class ForgotPasswordController {

    private final EmailService emailService;
    // Inject your UserService / UserRepository and PasswordEncoder here

    @Value("${app.base-url}")
    private String baseUrl;

    // Temporary in-memory token store: token -> (email, expiry)
    private record TokenData(String email, LocalDateTime expiry) {}
    private final Map<String, TokenData> tokenStore = new ConcurrentHashMap<>();

    public ForgotPasswordController(EmailService emailService) {
        this.emailService = emailService;
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, Model model) {
        // 1. Optional: Check if user exists in your DB first
        // if (!userRepository.existsByEmail(email)) { ... }

        // 2. Generate token valid for 15 minutes
        String token = UUID.randomUUID().toString();
        tokenStore.put(token, new TokenData(email, LocalDateTime.now().plusMinutes(15)));

        String resetLink = baseUrl + "/reset-password?token=" + token;

        try {
            emailService.sendResetPasswordEmail(email, resetLink);
            model.addAttribute("message", "If that email is registered, a reset link has been sent.");
        } catch (Exception e) {
            model.addAttribute("error", "Failed to send email. Please try again.");
        }

        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(@RequestParam String token, Model model) {
        TokenData data = tokenStore.get(token);

        if (data == null || data.expiry().isBefore(LocalDateTime.now())) {
            model.addAttribute("error", "Invalid or expired reset link.");
            return "forgot-password";
        }

        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@RequestParam String token,
                                       @RequestParam String newPassword,
                                       @RequestParam String confirmPassword,
                                       Model model) {
        TokenData data = tokenStore.get(token);

        if (data == null || data.expiry().isBefore(LocalDateTime.now())) {
            model.addAttribute("error", "Invalid or expired reset link.");
            return "forgot-password";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("token", token);
            model.addAttribute("error", "Passwords do not match.");
            return "reset-password";
        }

        // TODO: Update user's password in DB using PasswordEncoder:
        // User user = userRepository.findByEmail(data.email()).orElseThrow();
        // user.setPassword(passwordEncoder.encode(newPassword));
        // userRepository.save(user);

        tokenStore.remove(token); // Invalidate token after use
        return "redirect:/login?resetSuccess";
    }
}