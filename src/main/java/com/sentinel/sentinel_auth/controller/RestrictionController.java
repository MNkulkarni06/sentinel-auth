package com.sentinel.sentinel_auth.controller;

import com.sentinel.sentinel_auth.entity.Restriction;
import com.sentinel.sentinel_auth.entity.User;
import com.sentinel.sentinel_auth.repository.RestrictionRepository;
import com.sentinel.sentinel_auth.repository.UserRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/restrictions")
@Validated
public class RestrictionController {

    private final RestrictionRepository restrictionRepository;
    private final UserRepository userRepository;

    public RestrictionController(RestrictionRepository restrictionRepository, UserRepository userRepository) {
        this.restrictionRepository = restrictionRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/lock")
    public ResponseEntity<?> lockCategory(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam @NotNull(message = "User ID cannot be null") Long userId,
            @RequestParam @Pattern(regexp = "^[0-9]{4}$", message = "MCC must be exactly 4 digits") String mccCode,
            @RequestParam @NotBlank(message = "Category Name cannot be blank") String categoryName) {

        User user = validatePrincipalAccess(principal, userId);

        Optional<Restriction> existing = restrictionRepository.findByUserIdAndMccCode(userId, mccCode);
        Restriction restriction = existing.orElseGet(Restriction::new);

        restriction.setUser(user);
        restriction.setMccCode(mccCode);
        restriction.setCategoryName(categoryName);
        restriction.setLocked(true);
        restriction.setRequestUnlockTime(null);

        restrictionRepository.save(restriction);
        return ResponseEntity.ok(Map.of("message", "Category " + categoryName + " (MCC: " + mccCode + ") locked successfully."));
    }

    @PostMapping("/request-unlock")
    public ResponseEntity<?> requestUnlock(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam @NotNull(message = "User ID cannot be null") Long userId,
            @RequestParam @Pattern(regexp = "^[0-9]{4}$", message = "MCC must be exactly 4 digits") String mccCode) {

        validatePrincipalAccess(principal, userId);

        Restriction restriction = restrictionRepository.findByUserIdAndMccCode(userId, mccCode)
                .orElseThrow(() -> new IllegalArgumentException("No active restriction found for MCC: " + mccCode));

        restriction.setRequestUnlockTime(LocalDateTime.now());
        restrictionRepository.save(restriction);

        return ResponseEntity.ok(Map.of(
                "message", "Unlock request initiated. 48-hour cooling-off period active.",
                "unlockEligibleAt", LocalDateTime.now().plusHours(48)
        ));
    }

    private User validatePrincipalAccess(UserDetails principal, Long targetUserId) {
        User user = userRepository.findByUsername(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User identity not found"));

        if (!user.getId().equals(targetUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Forbidden: Access denied to user profile " + targetUserId);
        }
        return user;
    }
}