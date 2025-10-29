package ru.skillFactory.booking.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

public class Authorities {
    public static boolean hasAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ADMIN"::equals);
    }
}
