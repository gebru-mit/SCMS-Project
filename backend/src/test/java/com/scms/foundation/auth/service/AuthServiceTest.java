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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private InstructorRepository instructorRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        // use a fixed refresh token validity window (7 days) for tests
        authService = new AuthService(
                userRepository,
                refreshTokenRepository,
                instructorRepository,
                studentRepository,
                passwordEncoder,
                jwtUtil,
                7
        );
    }

    @Test
    void register_shouldThrowWhenEmailAlreadyExists() {
        RegisterRequest request = RegisterRequest.builder()
                .email("test@example.com")
                .password("Password123")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.STUDENT)
                .build();

        given(userRepository.existsByEmail("test@example.com")).willReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authService.register(request));

        verify(userRepository).existsByEmail("test@example.com");
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shouldCreateStudentForStudentRole() {
        RegisterRequest request = RegisterRequest.builder()
                .email("student@example.com")
                .password("Password123")
                .firstName("Stu")
                .lastName("Dent")
                .role(UserRole.STUDENT)
                .build();

        given(userRepository.existsByEmail("student@example.com")).willReturn(false);
        given(passwordEncoder.encode("Password123")).willReturn("hashed");

        User saved = new User();
        saved.setId(10L);
        saved.setEmail("student@example.com");
        saved.setRole(UserRole.STUDENT);
        given(userRepository.save(any(User.class))).willReturn(saved);

        given(jwtUtil.generateAccessToken(eq(10L), eq("student@example.com"), eq(UserRole.STUDENT.name())))
                .willReturn("access-token");
        given(jwtUtil.getAccessTokenValiditySeconds()).willReturn(3600L);

        TokenResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertNotNull(response.getRefreshToken());
        verify(studentRepository).save(any(Student.class));
        verify(instructorRepository, never()).save(any(Instructor.class));
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void login_shouldThrowWhenPasswordDoesNotMatch() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@example.com");
        request.setPassword("wrong");

        User user = new User();
        user.setEmail("user@example.com");
        user.setPasswordHash("encoded-correct");
        user.setIsActive(true);

        given(userRepository.findByEmail("user@example.com")).willReturn(Optional.of(user));
        given(passwordEncoder.matches("wrong", "encoded-correct")).willReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login(request));

        verify(userRepository).findByEmail("user@example.com");
        verify(userRepository, never()).save(any());
    }

    @Test
    void refresh_shouldThrowWhenTokenExpired() {
        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken("raw-token");

        RefreshToken stored = new RefreshToken();
        stored.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        stored.setUser(new User());

        // use anyString() because hashRefreshToken is static and not mocked, we only care that repository returns a value
        given(refreshTokenRepository.findByTokenHash(anyString())).willReturn(Optional.of(stored));

        assertThrows(InvalidRefreshTokenException.class, () -> authService.refresh(request));

        verify(refreshTokenRepository).delete(stored);
    }
}

