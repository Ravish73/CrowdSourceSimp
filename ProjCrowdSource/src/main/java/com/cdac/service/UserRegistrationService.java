package com.cdac.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.cdac.entities.Role;
import com.cdac.entities.User;
import com.cdac.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserRegistrationService {
	
	private final UserRepository userRepo;
	
	private final PasswordEncoder passEncoder;
	
	public User registerUser(String fullName,String email,String password) {
		String trimmedEmail = email.trim();
		if(userRepo.existsByEmailIgnoreCase(trimmedEmail)) {
			
			throw new IllegalArgumentException("Email is already registered");
				
		}
		
		String encodePass = passEncoder.encode(password);
		
		
		User user = new User(
				fullName.trim(),
				trimmedEmail,
				encodePass,
				Role.ROLE_TOURIST
				);
			
		return userRepo.save(user);
	}

}
