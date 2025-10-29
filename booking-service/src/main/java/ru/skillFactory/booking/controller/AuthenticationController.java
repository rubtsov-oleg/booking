package ru.skillFactory.booking.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;
import ru.skillFactory.booking.dto.auth.AuthenticationResponseDto;
import ru.skillFactory.booking.dto.auth.LoginRequestDto;
import ru.skillFactory.booking.dto.auth.RegistrationRequestDto;
import ru.skillFactory.booking.dto.user.UserManagementDto;
import ru.skillFactory.booking.exception.DuplicateResourceException;
import ru.skillFactory.booking.service.AuthenticationService;
import ru.skillFactory.booking.service.UserService;

import java.util.UUID;

@RestController
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    private final UserService userService;

    public AuthenticationController(AuthenticationService authenticationService, UserService userService) {
        this.authenticationService = authenticationService;
        this.userService = userService;
    }

    @PostMapping("/user/register")
    public ResponseEntity<AuthenticationResponseDto> register(
            @Valid @RequestBody RegistrationRequestDto registrationDto) {

        if (userService.existsByUsername(registrationDto.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }

        if (userService.existsByEmail(registrationDto.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        authenticationService.register(registrationDto);
        return ResponseEntity.ok(authenticationService.authenticate(
                new LoginRequestDto(registrationDto.getUsername(), registrationDto.getPassword())));
    }

    @PostMapping("/user/auth")
    public ResponseEntity<AuthenticationResponseDto> authenticate(
            @RequestBody LoginRequestDto request) {

        return ResponseEntity.ok(authenticationService.authenticate(request));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<AuthenticationResponseDto> refreshToken(
            HttpServletRequest request,
            HttpServletResponse response) {
        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new BadCredentialsException("Missing or invalid authorization header");
        }

        String refreshToken = authorizationHeader.substring(7);

        return ResponseEntity.ok(authenticationService.refreshToken(refreshToken));
    }

    @PostMapping("/user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createUser(@Valid @RequestBody UserManagementDto userDto) {
        if (userService.existsByUsername(userDto.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }
        if (userService.existsByEmail(userDto.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        authenticationService.createUser(userDto);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateUser(@RequestParam UUID userId,
                                           @Valid @RequestBody UserManagementDto userDto) {
        authenticationService.updateUser(userId, userDto);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@RequestParam UUID userId) {
        authenticationService.deleteUser(userId);
        return ResponseEntity.ok().build();
    }
}
