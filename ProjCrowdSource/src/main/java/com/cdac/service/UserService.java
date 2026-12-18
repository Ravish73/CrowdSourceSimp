package com.cdac.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cdac.entities.User;
import com.cdac.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<User> findAllOrdered() {
        return userRepository.findAllByOrderByFullNameAsc();
    }

    public User findByIdOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    }

    public User findByEmailOrThrow(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }
//    
//    public User findLoggedInUser() {
//    User loggedInUser = userRepository.findByEmail(principal.getName())
//    }
}
