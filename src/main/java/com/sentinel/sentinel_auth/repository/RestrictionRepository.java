package com.sentinel.sentinel_auth.repository;

import com.sentinel.sentinel_auth.entity.Restriction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestrictionRepository extends JpaRepository<Restriction, Long> {
    List<Restriction> findByUserIdAndMccCode(Long userId, String mccCode);
}