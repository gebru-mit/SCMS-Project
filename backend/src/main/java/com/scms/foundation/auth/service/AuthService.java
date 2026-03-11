package com.scms.foundation.auth.service;

import com.scms.common.exception.DuplicateEmailException;
import com.scms.common.exception.InvalidRefreshTokenException;
import com.scms.common.security.JwtUtil;
import com.scms.foundation.auth.domain.RefreshToken;
import com.scms.foundation.auth.dto.LoginRequest;
import com.scms.foundation.auth.dto.RefreshRequest;
import com.scms.foundation.auth.dto.RegisterRequest;
import com.scms.foundation.auth.dto.TokenResponse;
import com.scms.foundation.auth.repository.RefreshTokenRepository;
import com.scms.foundation.user.domain.Instructor;
import com.scms.foundation.user.domain.Student;
import com.scms.foundation.user.domain.User;
import com.scms.foundation.user.domain.UserRole;
import com.scms.foundation.user.repository.InstructorRepository;
import com.scms.foundation.user.repository.StudentRepository;
import com.scms.foundation.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final InstructorRepository instructorRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private final int refreshTokenValidityDays;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            InstructorRepository instructorRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            @Value("${jwt.refresh-token-validity-days:7}") int refreshTokenValidityDays) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.instructorRepository = instructorRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.refreshTokenValidityDays = refreshTokenValidityDays;
    }

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already registered");
        }
        User user = new User();
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setRole(request.getRole());
        user.setIsActive(true);
        user = userRepository.save(user);

        if (request.getRole() == UserRole.INSTRUCTOR) {
            Instructor instructor = new Instructor();
            instructor.setUser(user);
            instructorRepository.save(instructor);
        } else if (request.getRole() == UserRole.STUDENT) {
            Student student = new Student();
            student.setUser(user);
            student.setStudentNumber("STU-" + user.getId());
            student.setEnrollmentDate(LocalDate.now());
            studentRepository.save(student);
        }

        return buildTokenResponse(user);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!user.getIsActive()) {
            throw new BadCredentialsException("Account is disabled");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        return buildTokenResponse(user);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest request) {
        String tokenHash = hashRefreshToken(request.getRefreshToken());
        RefreshToken rt = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid or expired refresh token"));
        if (rt.getExpiresAt().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(rt);
            throw new InvalidRefreshTokenException("Refresh token expired");
        }
        User user = rt.getUser();
        if (!user.getIsActive()) {
            refreshTokenRepository.delete(rt);
            throw new InvalidRefreshTokenException("Account is disabled");
        }
        refreshTokenRepository.delete(rt);
        return buildTokenResponse(user);
    }

    @Transactional
    public void logout(RefreshRequest request) {
        String tokenHash = hashRefreshToken(request.getRefreshToken());
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(refreshTokenRepository::delete);
    }

    private TokenResponse buildTokenResponse(User user) {
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());
        String refreshTokenValue = generateRefreshTokenValue();
        String refreshTokenHash = hashRefreshToken(refreshTokenValue);
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(refreshTokenHash);
        rt.setExpiresAt(LocalDateTime.now().plusDays(refreshTokenValidityDays));
        refreshTokenRepository.save(rt);
        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .expiresInSeconds(jwtUtil.getAccessTokenValiditySeconds())
                .tokenType("Bearer")
                .build();
    }

    private static String generateRefreshTokenValue() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hashRefreshToken(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
