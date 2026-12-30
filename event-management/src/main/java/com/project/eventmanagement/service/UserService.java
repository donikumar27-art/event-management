package com.project.eventmanagement.service;

import com.project.eventmanagement.dto.UserForm;
import com.project.eventmanagement.model.User;
import com.project.eventmanagement.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User create(UserForm f, String role) {
        User u = new User();
        u.setUsername(f.getUsername().trim());
        u.setPassword(passwordEncoder.encode(f.getPassword()));
        u.setFullName(f.getFullName().trim());
        u.setEmail(f.getEmail().trim());
        u.setPhone(f.getPhone());
        u.setRole(role);
        return userRepository.save(u);
    }

    @Transactional
    public void toggleEnabled(Long id, String currentUsername) {
        User u = userRepository.findById(id).orElseThrow();
        if ("ADMIN".equals(u.getRole()) || u.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("This account cannot be disabled");
        }
        u.setEnabled(!u.isEnabled());
    }
}
