package com.bank.controller;

import com.bank.service.UserService;
import com.bank.user.User;
import com.bank.user.dto.RegisterRequest;
import com.bank.user.dto.UserResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    //  constructor injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.registerUser(request);
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getBalance()
        );
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(Authentication authentication) {
        User user = userService.getByUsername(authentication.getName());
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getBalance()
        );
    }
}

