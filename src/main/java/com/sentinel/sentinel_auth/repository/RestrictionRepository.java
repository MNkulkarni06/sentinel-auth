package com.sentinel.sentinel_auth.repository;

import com.sentinel.sentinel_auth.entity.Restriction;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RestrictionRepository extends JpaRepository<Restriction, Long> {

    Optional<Restriction> findByUserIdAndMccCode(Long userId, String mccCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Restriction r WHERE r.user.id = :userId AND r.mccCode = :mccCode")
    Optional<Restriction> findByUserIdAndMccCodeWithLock(@Param("userId") Long userId, @Param("mccCode") String mccCode);
}