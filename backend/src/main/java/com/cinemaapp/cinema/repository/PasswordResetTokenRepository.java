package com.cinemaapp.cinema.repository;

import com.cinemaapp.cinema.entity.Fan;
import com.cinemaapp.cinema.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    void deleteAllByFan(Fan fan);
}