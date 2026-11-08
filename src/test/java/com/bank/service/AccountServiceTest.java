package com.bank.service;

import com.bank.exception.AmountInvalidException;
import com.bank.transaction.TransactionRepository;
import com.bank.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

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
}
