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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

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

        verify(userRepository, never()).findByUsernameForUpdate("alice");
    }

    @Test
    void withdrawShouldRejectAmountGreaterThanBalance() {

        User user = new User();
        user.setUsername("alice");
        user.setBalance(new BigDecimal("100.00"));

        when(userRepository.findByUsernameForUpdate("alice"))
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

    when(userRepository.findByUsernameForUpdate("alice"))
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

    when(userRepository.findByUsernameForUpdate("alice"))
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

    @Test
    void transferShouldMoveMoneyBetweenUsersAndCreateTransactions() {
        User alice = new User();
        alice.setUsername("alice");
        alice.setBalance(new BigDecimal("100.00"));

        User bob = new User();
        bob.setUsername("bob");
        bob.setBalance(new BigDecimal("20.00"));

        when(userRepository.findByUsernameForUpdate("alice"))
            .thenReturn(Optional.of(alice));

        when(userRepository.findByUsernameForUpdate("bob"))
            .thenReturn(Optional.of(bob));

        accountService.transfer(
            "alice",
            "bob",
            new BigDecimal("40.00")
        );

        assertEquals(
            0,
            alice.getBalance().compareTo(new BigDecimal("60.00"))
        );

        assertEquals(
            0,
            bob.getBalance().compareTo(new BigDecimal("60.00"))
        );

        verify(userRepository).save(alice);
        verify(userRepository).save(bob);

        verify(transactionRepository, times(2))
            .save(any(Transaction.class));
        }
}
