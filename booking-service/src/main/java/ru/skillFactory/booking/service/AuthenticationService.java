package ru.skillFactory.booking.service;

import ru.skillFactory.booking.dto.auth.AuthenticationResponseDto;
import ru.skillFactory.booking.dto.auth.LoginRequestDto;
import ru.skillFactory.booking.dto.auth.RegistrationRequestDto;
import ru.skillFactory.booking.dto.user.UserManagementDto;

import java.util.UUID;

public interface AuthenticationService {

    AuthenticationResponseDto authenticate(LoginRequestDto request);

    void register(RegistrationRequestDto request);

    AuthenticationResponseDto refreshToken(String refreshToken);

    void createUser(UserManagementDto userDto);

    void updateUser(UUID userId, UserManagementDto userDto);

    void deleteUser(UUID userId);
}
