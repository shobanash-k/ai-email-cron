package com.airecruiter.mailcron.repository;

import com.airecruiter.mailcron.entity.PendingEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PendingEmailRepository extends JpaRepository<PendingEmail, Long> {
    List<PendingEmail> findByIsProcessTrueAndActiveTrue();
}
