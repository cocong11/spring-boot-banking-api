package com.bank.service;

import com.bank.exception.UserNotFoundException;
import com.bank.exception.UsernameAlreadyExistsException;
import com.bank.user.User;
import com.bank.user.UserRepository;
import com.bank.user.dto.RegisterRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UsernameAlreadyExistsException("Username already exists");
        }

        // Create the persistence entity on the server
        User user = new User();

        user.setUsername(request.getUsername());

        // Hash the password before storing it
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Every new account starts with a zero balance
        user.setBalance(BigDecimal.ZERO);

        return userRepository.save(user);
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
