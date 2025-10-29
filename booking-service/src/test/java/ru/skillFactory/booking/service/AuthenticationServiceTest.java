package ru.skillFactory.booking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.skillFactory.booking.dto.auth.AuthenticationResponseDto;
import ru.skillFactory.booking.dto.auth.LoginRequestDto;
import ru.skillFactory.booking.dto.auth.RegistrationRequestDto;
import ru.skillFactory.booking.dto.user.UserManagementDto;
import ru.skillFactory.booking.exception.BusinessException;
import ru.skillFactory.booking.exception.ResourceNotFoundException;
import ru.skillFactory.booking.model.auth.Role;
import ru.skillFactory.booking.model.auth.Token;
import ru.skillFactory.booking.model.auth.User;
import ru.skillFactory.booking.repository.TokenRepository;
import ru.skillFactory.booking.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private TokenRepository tokenRepository;

    @InjectMocks
    private ru.skillFactory.booking.service.impl.AuthenticationServiceImpl authenticationService;

    private User testUser;
    private LoginRequestDto loginRequest;
    private RegistrationRequestDto registrationRequest;
    private UserManagementDto userManagementDto;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setRole(Role.USER);

        loginRequest = new LoginRequestDto();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password");

        registrationRequest = new RegistrationRequestDto();
        registrationRequest.setUsername("newuser");
        registrationRequest.setEmail("newuser@example.com");
        registrationRequest.setPassword("password");

        userManagementDto = new UserManagementDto();
        userManagementDto.setUsername("adminuser");
        userManagementDto.setEmail("admin@example.com");
        userManagementDto.setPassword("password");
        userManagementDto.setRole(Role.ADMIN);
    }

    @Test
    void testAuthenticate_Success() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(jwtService.generateAccessToken(testUser)).thenReturn("accessToken");
        when(jwtService.generateRefreshToken(testUser)).thenReturn("refreshToken");
        when(tokenRepository.findAllAccessTokenByUser(testUser.getId())).thenReturn(List.of());
        when(tokenRepository.save(any(Token.class))).thenReturn(new Token());

        AuthenticationResponseDto result = authenticationService.authenticate(loginRequest);

        assertNotNull(result);
        assertEquals("accessToken", result.getAccessToken());
        assertEquals("refreshToken", result.getRefreshToken());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService).generateAccessToken(testUser);
        verify(jwtService).generateRefreshToken(testUser);
    }

    @Test
    void testRegister_Success() {
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        authenticationService.register(registrationRequest);

        verify(passwordEncoder).encode("password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRefreshToken_Success() {
        String refreshToken = "validRefreshToken";
        when(jwtService.extractUsername(refreshToken)).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(jwtService.isValidRefresh(refreshToken, testUser)).thenReturn(true);
        when(jwtService.generateAccessToken(testUser)).thenReturn("newAccessToken");
        when(jwtService.generateRefreshToken(testUser)).thenReturn("newRefreshToken");
        when(tokenRepository.findAllAccessTokenByUser(testUser.getId())).thenReturn(List.of());
        when(tokenRepository.save(any(Token.class))).thenReturn(new Token());

        AuthenticationResponseDto result = authenticationService.refreshToken(refreshToken);

        assertNotNull(result);
        assertEquals("newAccessToken", result.getAccessToken());
        assertEquals("newRefreshToken", result.getRefreshToken());
        verify(jwtService).isValidRefresh(refreshToken, testUser);
    }

    @Test
    void testRefreshToken_InvalidToken_ShouldThrowException() {
        String refreshToken = "invalidRefreshToken";
        when(jwtService.extractUsername(refreshToken)).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(jwtService.isValidRefresh(refreshToken, testUser)).thenReturn(false);

        assertThrows(BusinessException.class, () -> authenticationService.refreshToken(refreshToken));
    }

    @Test
    void testCreateUser_Success() {
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        authenticationService.createUser(userManagementDto);

        verify(passwordEncoder).encode("password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testUpdateUser_Success() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        authenticationService.updateUser(userId, userManagementDto);

        verify(userRepository).findById(userId);
        verify(passwordEncoder).encode("password");
        verify(userRepository).save(testUser);
    }

    @Test
    void testUpdateUser_UserNotFound_ShouldThrowException() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                authenticationService.updateUser(userId, userManagementDto));
    }

    @Test
    void testDeleteUser_Success() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(tokenRepository.findAllAccessTokenByUser(testUser.getId())).thenReturn(List.of());
        doNothing().when(userRepository).delete(testUser);

        authenticationService.deleteUser(userId);

        verify(userRepository).findById(userId);
        verify(userRepository).delete(testUser);
    }

    @Test
    void testDeleteUser_UserNotFound_ShouldThrowException() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                authenticationService.deleteUser(userId));
    }
}
