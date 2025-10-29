package ru.skillFactory.booking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import ru.skillFactory.booking.model.auth.Role;
import ru.skillFactory.booking.model.auth.Token;
import ru.skillFactory.booking.model.auth.User;
import ru.skillFactory.booking.repository.TokenRepository;
import ru.skillFactory.booking.service.impl.JwtServiceImpl;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JwtServiceTest {

    @Mock
    private TokenRepository tokenRepository;

    @InjectMocks
    private JwtServiceImpl jwtService;

    private User user;

    private static final String TEST_SECRET_BASE64URL = "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE";

    private static final long ACCESS_TTL_MS = 1_000L;
    private static final long REFRESH_TTL_MS = 5_000L;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");
        user.setRole(Role.USER);

        ReflectionTestUtils.setField(jwtService, "secretKey", TEST_SECRET_BASE64URL);
        ReflectionTestUtils.setField(jwtService, "accessTokenExpiration", ACCESS_TTL_MS);
        ReflectionTestUtils.setField(jwtService, "refreshTokenExpiration", REFRESH_TTL_MS);

        Token activeAccess = mock(Token.class);
        when(activeAccess.isLoggedOut()).thenReturn(false);
        Token activeRefresh = mock(Token.class);
        when(activeRefresh.isLoggedOut()).thenReturn(false);

        lenient().when(tokenRepository.findByAccessToken(anyString()))
                .thenReturn(Optional.of(activeAccess));
        lenient().when(tokenRepository.findByRefreshToken(anyString()))
                .thenReturn(Optional.of(activeRefresh));
    }

    @Test
    void testGenerateAccessToken() {
        String token = jwtService.generateAccessToken(user);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testGenerateRefreshToken() {
        String token = jwtService.generateRefreshToken(user);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testExtractUsername() {
        String token = jwtService.generateAccessToken(user);
        String extractedUsername = jwtService.extractUsername(token);
        assertEquals(user.getUsername(), extractedUsername);
    }

    @Test
    void testIsValidAccess() {
        String token = jwtService.generateAccessToken(user);
        boolean isValid = jwtService.isValid(token, user);
        assertTrue(isValid);
    }

    @Test
    void testIsValidRefresh() {
        String token = jwtService.generateRefreshToken(user);
        boolean isValid = jwtService.isValidRefresh(token, user);
        assertTrue(isValid);
    }

    @Test
    void testIsValidAccess_WithWrongUser_ShouldReturnFalse() {
        User wrongUser = new User();
        wrongUser.setId(UUID.randomUUID());
        wrongUser.setUsername("wronguser");
        wrongUser.setRole(Role.USER);

        String token = jwtService.generateAccessToken(user);
        boolean isValid = jwtService.isValid(token, wrongUser);
        assertFalse(isValid);
    }

    @Test
    void testIsValidAccess_WithExpiredToken_ShouldReturnFalse() throws InterruptedException {
        String token = jwtService.generateAccessToken(user);

        Thread.sleep(ACCESS_TTL_MS + 200);

        boolean isValid;
        try {
            isValid = jwtService.isValid(token, user);
        } catch (io.jsonwebtoken.ExpiredJwtException ex) {
            isValid = false;
        }
        assertFalse(isValid);
    }
}
