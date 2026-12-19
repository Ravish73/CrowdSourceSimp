package com.cdac.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdac.dto.RegisterRequest;
import com.cdac.service.UserRegistrationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class RegisterController {

	
	private final UserRegistrationService regService;
	
	
	@GetMapping("/register")
	public String regForm(Model model) {
		
		model.addAttribute("registerRequest", new RegisterRequest());
		
		return "/register";
	}
	
	@PostMapping("/register")
	public String registerUser(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
			BindingResult result,RedirectAttributes redirectAttributes) {
		
		if(result.hasErrors()) {
			
			return "/register";
		}
		
		if(!request.getPassowrd().equals(request.getConfirmPassword())) {
			
			result.rejectValue("confirmPassword","password.mismatch",
					"Password and confirm password do not match");
			return "register";
		}
		
		try {
			regService.registerUser(request.getFullName(), 
					request.getEmail(), request.getPassowrd());
			
			redirectAttributes.addFlashAttribute("successMessage", "Registration successfull! ");
			return "redirect:/login";
		}catch(IllegalArgumentException ex) {
			result.rejectValue("email", "email exist",ex.getMessage());
		
		}
			
		
		return "/register";
		
	}
	
	
	
}
