package com.bank.controller;

import com.bank.service.UserService;
import com.bank.user.User;
import com.bank.user.dto.RegisterRequest;
import com.bank.user.dto.UserResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    //  constructor injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public UserResponse register(@RequestBody RegisterRequest request) {
        User user = userService.registerUser(request);
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getBalance()
        );
    }

    @GetMapping("/{username}")
    public UserResponse getUser(@PathVariable String username) {
        User user = userService.getByUsername(username);
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getBalance()
        );
    }
}

