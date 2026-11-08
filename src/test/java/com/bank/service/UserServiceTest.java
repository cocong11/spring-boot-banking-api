package com.bank.service;

import com.bank.user.User;
import com.bank.user.UserRepository;
import com.bank.user.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUserShouldCreateUserWithZeroBalance() {

        RegisterRequest request = new RegisterRequest();
        request.setUsername("alice");
        request.setPassword("Password123");

        when(userRepository.existsByUsername("alice"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("hashed-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = userService.registerUser(request);

        assertEquals("alice", savedUser.getUsername());
        assertEquals("hashed-password", savedUser.getPassword());

        assertEquals(
                0,
                savedUser.getBalance().compareTo(BigDecimal.ZERO)
        );
    }
}
