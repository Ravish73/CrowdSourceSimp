package com.cdac.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.cdac.dto.AuthRequest;
import com.cdac.dto.AuthResponse;
import com.cdac.service.AuthService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final AuthService authService;

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    /**
     * Form login handler that issues a stateless JWT stored in an HttpOnly cookie.
     */
    @PostMapping("/login")
    public String loginWithForm(@RequestParam String username,
                                @RequestParam String password,
                                HttpServletResponse response) {
        try {
            AuthResponse auth = authService.login(username, password);
            authService.attachJwtCookie(response, auth.getToken());
            return "redirect:" + auth.getRedirectUrl();
        } catch (AuthenticationException ex) {
            return "redirect:/login?error";
        }
    }

    /**
     * JSON API login endpoint returning a Bearer JWT token for API clients.
     */
    @PostMapping("/api/auth/login")
    @ResponseBody
    public ResponseEntity<?> loginApi(@Valid @RequestBody AuthRequest request,
                                      HttpServletResponse response) {
        try {
            AuthResponse auth = authService.login(request.getEmail(), request.getPassword());
            authService.attachJwtCookie(response, auth.getToken());
            return ResponseEntity.ok(auth);
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(java.util.Map.of("error", "Invalid email or password"));
        }
    }
}
