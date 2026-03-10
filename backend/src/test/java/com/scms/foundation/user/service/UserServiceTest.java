package com.scms.foundation.user.service;

import com.scms.common.exception.ResourceNotFoundException;
import com.scms.foundation.user.domain.User;
import com.scms.foundation.user.dto.UpdateProfileRequest;
import com.scms.foundation.user.dto.UserProfileResponse;
import com.scms.foundation.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getProfile_shouldThrowWhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getProfile(1L));
    }

    @Test
    void updateProfile_shouldUpdateAllowedFields() {
        User existing = new User();
        existing.setId(5L);
        existing.setFirstName("Old");
        existing.setLastName("Name");

        when(userRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0, User.class));

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFirstName("New");
        request.setLastName("User");
        request.setPhoneNumber(" 12345 ");

        UserProfileResponse response = userService.updateProfile(5L, request);

        assertNotNull(response);
        assertEquals("New", response.getFirstName());
        assertEquals("User", response.getLastName());
        assertEquals("12345", response.getPhoneNumber());
        verify(userRepository).save(any(User.class));
    }
}

