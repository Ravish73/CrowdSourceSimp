package com.cdac.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor

public class RegisterRequest {

	@NotBlank(message = "Full name is Required")
	private String fullName;

	@NotBlank(message = "Email is required")
	@Email(message = "Enter a vaild email address")
	private String email;

	@NotBlank(message = "Password is required")
	@Size(min = 8, max = 20, message = "Password must be between 8 and 20 characters")
	@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,20}$", 
	message = "Password must contain uppercase, lowercase, digit and special character")
	private String password;
	
	
	@NotBlank(message = "Please confirm your password")
	private String confirmPassword;

}
