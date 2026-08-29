package com.sentinel.sentinel_auth;

import com.sentinel.sentinel_auth.dto.TransactionRequestDTO;
import com.sentinel.sentinel_auth.entity.User;
import com.sentinel.sentinel_auth.repository.UserRepository;
import com.sentinel.sentinel_auth.service.TransactionEngineService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
class ConcurrencyIntegrationTest {

    @Autowired
    private TransactionEngineService transactionEngineService;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Concurrency Test: Two simultaneous $60 transactions against $100 balance never results in negative funds")
    void testConcurrentTransactionsNeverOverdraw() throws InterruptedException {
        // Setup user with $100 balance
        User user = new User("concurrent_user", "pass", new BigDecimal("100.00"));
        user = userRepository.save(user);
        final Long userId = user.getId();

        int threadCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger approvedCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    latch.await(); // Synchronize thread start
                    var response = transactionEngineService.evaluateTransaction(
                            new TransactionRequestDTO(userId, new BigDecimal("60.00"), "5812")
                    );
                    if ("APPROVED".equals(response.getStatus())) {
                        approvedCount.incrementAndGet();
                    }
                } catch (Exception ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        latch.countDown(); // Release threads simultaneously
        doneLatch.await();
        executor.shutdown();

        User finalUser = userRepository.findById(userId).orElseThrow();

        // Exactly one transaction should be approved, one rejected; balance must be exactly $40.00
        assertEquals(1, approvedCount.get(), "Only 1 transaction should approve with $100 balance and two $60 requests");
        assertEquals(new BigDecimal("40.00"), finalUser.getCurrentBalance(), "Final balance must never go negative");
    }
}