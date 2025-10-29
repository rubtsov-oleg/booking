package ru.skillFactory.booking.service;

import io.jsonwebtoken.Claims;
import org.springframework.security.core.userdetails.UserDetails;
import ru.skillFactory.booking.model.auth.User;

import java.util.function.Function;

public interface JwtService {
    boolean isValid(String token, UserDetails user);

    boolean isValidRefresh(String token, User user);

    String extractUsername(String token);

    <T> T extractClaim(String token, Function<Claims, T> resolver);

    String generateAccessToken(User user);

    String generateRefreshToken(User user);
}
