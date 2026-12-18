package com.cdac.security;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.entities.User;
import com.cdac.repository.UserRepository;

import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@Service
@Transactional(readOnly = true )
public class CustomUserDetailsService implements UserDetailsService
{
      private final  UserRepository userRepo;
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException 
	{  
		User details =userRepo.findByEmailIgnoreCase(email)
				.orElseThrow(()-> new UsernameNotFoundException("user not found!!!"));
			return new CustomUserDetails (details);

	
	}

}
