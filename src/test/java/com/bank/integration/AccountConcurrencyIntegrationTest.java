package com.bank.integration;

import com.bank.service.AccountService;
import com.bank.transaction.TransactionRepository;
import com.bank.user.User;
import com.bank.user.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        properties = "jwt.secret=test-secret-key-012345678901234567890123456789"
)
public class AccountConcurrencyIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        userRepository.deleteAll();

        User user = new User();
        user.setUsername("race_alice");
        user.setPassword("test-password");
        user.setBalance(BigDecimal.ZERO);

        userRepository.saveAndFlush(user);
    }

    @AfterEach
    void cleanUp() {
        transactionRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void concurrentDepositsShouldNotLoseMoney() throws Exception {

        CountDownLatch bothThreadsReady = new CountDownLatch(2);
        CountDownLatch startTogether = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<?> first = executor.submit(() -> {
                bothThreadsReady.countDown();
                await(startTogether);

                accountService.deposit(
                        "race_alice",
                        new BigDecimal("100.00")
                );
            });

            Future<?> second = executor.submit(() -> {
                bothThreadsReady.countDown();
                await(startTogether);

                accountService.deposit(
                        "race_alice",
                        new BigDecimal("100.00")
                );
            });

            assertTrue(
                    bothThreadsReady.await(10, TimeUnit.SECONDS)
            );

            startTogether.countDown();

            first.get(10, TimeUnit.SECONDS);
            second.get(10, TimeUnit.SECONDS);

            User result = userRepository
                    .findByUsername("race_alice")
                    .orElseThrow();

            assertEquals(
                    0,
                    result.getBalance()
                            .compareTo(new BigDecimal("200.00"))
            );

        } finally {
            startTogether.countDown();
            executor.shutdownNow();
        }
    }

    private void await(CountDownLatch latch) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                        "Timed out waiting for concurrent test"
                );
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(ex);
        }
    }

    @Test
    void oppositeDirectionTransfersShouldCompleteWithoutDeadlock() throws Exception {
        User alice = new User();
        alice.setUsername("transfer_alice");
        alice.setPassword("test-password");
        alice.setBalance(new BigDecimal("100.00"));

        User bob = new User();
        bob.setUsername("transfer_bob");
        bob.setPassword("test-password");
        bob.setBalance(new BigDecimal("100.00"));

        userRepository.saveAndFlush(alice);
        userRepository.saveAndFlush(bob);

        CountDownLatch bothThreadsReady = new CountDownLatch(2);
        CountDownLatch startTogether = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<?> first = executor.submit(() -> {
                bothThreadsReady.countDown();
                await(startTogether);

                accountService.transfer(
                    "transfer_alice",
                    "transfer_bob",
                    new BigDecimal("10.00")
                );
            });

            Future<?> second = executor.submit(() -> {
                bothThreadsReady.countDown();
                await(startTogether);

                accountService.transfer(
                    "transfer_bob",
                    "transfer_alice",
                    new BigDecimal("20.00")
                );
            });

            assertTrue(
                bothThreadsReady.await(10, TimeUnit.SECONDS)
            );

            startTogether.countDown();

            first.get(10, TimeUnit.SECONDS);
            second.get(10, TimeUnit.SECONDS);

            User aliceResult = userRepository
                .findByUsername("transfer_alice")
                .orElseThrow();

            User bobResult = userRepository
                .findByUsername("transfer_bob")
                .orElseThrow();

            assertEquals(
                0,
                aliceResult.getBalance()
                        .compareTo(new BigDecimal("110.00"))
            );

            assertEquals(
                0,
                bobResult.getBalance()
                        .compareTo(new BigDecimal("90.00"))
            );

            BigDecimal totalBalance = aliceResult.getBalance()
                .add(bobResult.getBalance());

            assertEquals(
                0,
                totalBalance.compareTo(new BigDecimal("200.00"))
            );

            assertEquals(
                4,
                transactionRepository.count()
            );

        } finally {
        startTogether.countDown();
        executor.shutdownNow();
        }
    }
}
