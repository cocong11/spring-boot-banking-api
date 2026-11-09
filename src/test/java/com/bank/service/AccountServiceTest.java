package com.bank.service;

import com.bank.exception.AmountInvalidException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.transaction.TransactionRepository;
import com.bank.transaction.Transaction;
import com.bank.user.User;
import com.bank.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void depositShouldRejectNegativeAmount() {
        assertThrows(
                AmountInvalidException.class,
                () -> accountService.deposit("alice", new BigDecimal("-10"))
        );

        verify(userRepository, never()).findByUsername("alice");
    }

    @Test
    void withdrawShouldRejectAmountGreaterThanBalance() {

        User user = new User();
        user.setUsername("alice");
        user.setBalance(new BigDecimal("100.00"));

        when(userRepository.findByUsername("alice"))
            .thenReturn(Optional.of(user));

        assertThrows(
            InsufficientBalanceException.class,
            () -> accountService.withdraw(
                    "alice",
                    new BigDecimal("1000.00")
                )
        );

        assertEquals(
            0,
            user.getBalance().compareTo(new BigDecimal("100.00"))
        );

        verify(userRepository, never())
            .save(any(User.class));

        verify(transactionRepository, never())
            .save(any(Transaction.class));
    }

    @Test
    void depositShouldIncreaseBalanceAndCreateTransaction() {

    User user = new User();
    user.setUsername("alice");
    user.setBalance(BigDecimal.ZERO);

    when(userRepository.findByUsername("alice"))
            .thenReturn(Optional.of(user));

    BigDecimal newBalance = accountService.deposit(
            "alice",
            new BigDecimal("100.00")
    );

    assertEquals(
            0,
            newBalance.compareTo(new BigDecimal("100.00"))
    );

    assertEquals(
            0,
            user.getBalance().compareTo(new BigDecimal("100.00"))
    );

    verify(userRepository)
            .save(user);

    verify(transactionRepository)
            .save(any(Transaction.class));
    }

    @Test
    void withdrawShouldDecreaseBalanceAndCreateTransaction() {

    User user = new User();
    user.setUsername("alice");
    user.setBalance(new BigDecimal("100.00"));

    when(userRepository.findByUsername("alice"))
            .thenReturn(Optional.of(user));

    BigDecimal newBalance = accountService.withdraw(
            "alice",
            new BigDecimal("40.00")
    );

    assertEquals(
            0,
            newBalance.compareTo(new BigDecimal("60.00"))
    );

    assertEquals(
            0,
            user.getBalance().compareTo(new BigDecimal("60.00"))
    );

    verify(userRepository)
            .save(user);

    verify(transactionRepository)
            .save(any(Transaction.class));
    }
}
