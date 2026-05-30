package com.ritualtodo.service;

import com.ritualtodo.dto.SignupRequest;
import com.ritualtodo.entity.Category;
import com.ritualtodo.entity.User;
import com.ritualtodo.repository.UserRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TaskService taskService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       @Lazy TaskService taskService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.taskService = taskService;
    }

    /**
     * Register a new user:
     * 1. BCrypt-hash the password (never store plaintext)
     * 2. Persist the user
     * 3. Seed 18 default tasks
     */
    @Transactional
    public User createUser(SignupRequest request) {
        Category category = Category.valueOf(request.category().toUpperCase());

        User user = User.builder()
                .name(request.name())
                .email(request.email().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .category(category)
                .build();

        User saved = userRepository.save(user);

        // Seed default tasks exactly once at signup
        taskService.seedDefaultTasks(saved.getId(), category);

        return saved;
    }

    /** Find user by email — used during login. */
    public User findByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
