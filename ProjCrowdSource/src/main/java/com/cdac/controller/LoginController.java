package com.cdac.controller;

import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import com.cdac.service.TouristPlaceService;

import lombok.RequiredArgsConstructor;

@Controller

@RequestMapping("/")
public class LoginController {

    

    @GetMapping
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    

  

    
}
