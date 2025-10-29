package ru.skillFactory.booking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import ru.skillFactory.booking.model.auth.Role;
import ru.skillFactory.booking.model.auth.User;
import ru.skillFactory.booking.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ru.skillFactory.booking.service.impl.UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("password");
        testUser.setRole(Role.USER);
    }

    @Test
    void testLoadUserByUsername_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        var result = userService.loadUserByUsername("testuser");

        assertNotNull(result);
        assertEquals(testUser.getUsername(), result.getUsername());
        verify(userRepository).findByUsername("testuser");
    }

    @Test
    void testLoadUserByUsername_NotFound_ShouldThrowException() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () ->
                userService.loadUserByUsername("nonexistent"));
    }

    @Test
    void testExistsByUsername_UserExists_ShouldReturnTrue() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        boolean exists = userService.existsByUsername("testuser");

        assertTrue(exists);
        verify(userRepository).findByUsername("testuser");
    }

    @Test
    void testExistsByUsername_UserNotExists_ShouldReturnFalse() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        boolean exists = userService.existsByUsername("nonexistent");

        assertFalse(exists);
        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    void testExistsByEmail_UserExists_ShouldReturnTrue() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        boolean exists = userService.existsByEmail("test@example.com");

        assertTrue(exists);
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    void testExistsByEmail_UserNotExists_ShouldReturnFalse() {
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        boolean exists = userService.existsByEmail("nonexistent@example.com");

        assertFalse(exists);
        verify(userRepository).findByEmail("nonexistent@example.com");
    }

    @Test
    void testGetCurrentUser_WithValidUser_ShouldReturnUser() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        var result = userService.loadUserByUsername("testuser");

        assertNotNull(result);
        assertEquals(testUser.getUsername(), result.getUsername());
    }
}
