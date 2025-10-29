package ru.skillFactory.booking.service;

import org.springframework.security.core.userdetails.UserDetailsService;
import ru.skillFactory.booking.model.auth.User;

public interface UserService extends UserDetailsService {
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    User getCurrentUser();
}
