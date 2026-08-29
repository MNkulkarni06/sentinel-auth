package com.sentinel.sentinel_auth.service;

import com.sentinel.sentinel_auth.dto.TransactionRequestDTO;
import com.sentinel.sentinel_auth.dto.TransactionResponseDTO;
import com.sentinel.sentinel_auth.entity.Restriction;
import com.sentinel.sentinel_auth.entity.User;
import com.sentinel.sentinel_auth.repository.RestrictionRepository;
import com.sentinel.sentinel_auth.repository.TransactionRepository;
import com.sentinel.sentinel_auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionEngineServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RestrictionRepository restrictionRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionEngineService transactionEngineService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("test_user", "hashed_pass", new BigDecimal("100.00"));
        testUser.setId(1L);
    }

    @ParameterizedTest(name = "Count={0} -> Expected Status={1}")
    @CsvSource({
            "4, APPROVED",
            "5, REJECTED_VELOCITY",
            "6, REJECTED_VELOCITY"
    })
    @DisplayName("Velocity Check: Evaluates 4 vs 5 vs 6 recent transactions")
    void testVelocityCheckThresholds(long mockTxCount, String expectedStatus) {
        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(transactionRepository.countByUserIdAndTimestampAfter(eq(1L), any(LocalDateTime.class))).thenReturn(mockTxCount);

        if ("APPROVED".equals(expectedStatus)) {
            when(restrictionRepository.findByUserIdAndMccCodeWithLock(1L, "5812")).thenReturn(Optional.empty());
        }

        TransactionRequestDTO request = new TransactionRequestDTO(1L, new BigDecimal("10.00"), "5812");
        TransactionResponseDTO response = transactionEngineService.evaluateTransaction(request);

        assertEquals(expectedStatus, response.getStatus());
    }

    @Test
    @DisplayName("Balance Check: Exactly equal balance approves transaction")
    void testBalanceCheck_ExactAmount_Approves() {
        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(transactionRepository.countByUserIdAndTimestampAfter(eq(1L), any(LocalDateTime.class))).thenReturn(0L);
        when(restrictionRepository.findByUserIdAndMccCodeWithLock(1L, "5812")).thenReturn(Optional.empty());

        TransactionRequestDTO request = new TransactionRequestDTO(1L, new BigDecimal("100.00"), "5812");
        TransactionResponseDTO response = transactionEngineService.evaluateTransaction(request);

        assertEquals("APPROVED", response.getStatus());
        assertEquals(new BigDecimal("0.00"), response.getRemainingBalance());
    }

    @Test
    @DisplayName("Balance Check: Amount one cent over balance rejects with INSUFFICIENT_FUNDS")
    void testBalanceCheck_OneCentOver_Rejects() {
        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(transactionRepository.countByUserIdAndTimestampAfter(eq(1L), any(LocalDateTime.class))).thenReturn(0L);

        TransactionRequestDTO request = new TransactionRequestDTO(1L, new BigDecimal("100.01"), "5812");
        TransactionResponseDTO response = transactionEngineService.evaluateTransaction(request);

        assertEquals("REJECTED_INSUFFICIENT_FUNDS", response.getStatus());
        assertEquals(new BigDecimal("100.00"), response.getRemainingBalance());
    }

    @Test
    @DisplayName("MCC Firewall: Locked with NO unlock request rejects immediately")
    void testMccFirewall_LockedNoUnlockRequest_Rejects() {
        Restriction lockedRestriction = new Restriction(testUser, "Gambling", "7995", true);

        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(transactionRepository.countByUserIdAndTimestampAfter(eq(1L), any(LocalDateTime.class))).thenReturn(0L);
        when(restrictionRepository.findByUserIdAndMccCodeWithLock(1L, "7995")).thenReturn(Optional.of(lockedRestriction));

        TransactionRequestDTO request = new TransactionRequestDTO(1L, new BigDecimal("10.00"), "7995");
        TransactionResponseDTO response = transactionEngineService.evaluateTransaction(request);

        assertEquals("REJECTED_MCC_FIREWALL", response.getStatus());
        assertTrue(response.getMessage().contains("currently locked"));
    }

    @Test
    @DisplayName("MCC Firewall: Unlock requested < 48 hours ago rejects during cooling-off window")
    void testMccFirewall_WithinCoolingOffPeriod_Rejects() {
        Restriction restriction = new Restriction(testUser, "Gambling", "7995", true);
        restriction.setRequestUnlockTime(LocalDateTime.now().minusHours(24)); // Only 24 hours elapsed

        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(transactionRepository.countByUserIdAndTimestampAfter(eq(1L), any(LocalDateTime.class))).thenReturn(0L);
        when(restrictionRepository.findByUserIdAndMccCodeWithLock(1L, "7995")).thenReturn(Optional.of(restriction));

        TransactionRequestDTO request = new TransactionRequestDTO(1L, new BigDecimal("10.00"), "7995");
        TransactionResponseDTO response = transactionEngineService.evaluateTransaction(request);

        assertEquals("REJECTED_MCC_FIREWALL", response.getStatus());
        assertTrue(response.getMessage().contains("48-hour cooling-off period"));
    }

    @Test
    @DisplayName("MCC Firewall: Unlock requested > 48 hours ago automatically clears lock and approves")
    void testMccFirewall_AfterCoolingOffPeriod_AutoUnlocksAndApproves() {
        Restriction restriction = new Restriction(testUser, "Gambling", "7995", true);
        restriction.setRequestUnlockTime(LocalDateTime.now().minusHours(49)); // 49 hours elapsed

        when(userRepository.findByIdWithLock(1L)).thenReturn(Optional.of(testUser));
        when(transactionRepository.countByUserIdAndTimestampAfter(eq(1L), any(LocalDateTime.class))).thenReturn(0L);
        when(restrictionRepository.findByUserIdAndMccCodeWithLock(1L, "7995")).thenReturn(Optional.of(restriction));

        TransactionRequestDTO request = new TransactionRequestDTO(1L, new BigDecimal("10.00"), "7995");
        TransactionResponseDTO response = transactionEngineService.evaluateTransaction(request);

        assertFalse(restriction.isLocked());
        assertEquals("APPROVED", response.getStatus());
        assertEquals(new BigDecimal("90.00"), response.getRemainingBalance());
        verify(restrictionRepository).save(restriction);
    }
}