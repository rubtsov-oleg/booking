package ru.skillFactory.booking.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.skillFactory.booking.dto.booking.BookingRequestDto;
import ru.skillFactory.booking.dto.booking.BookingResponseDto;
import ru.skillFactory.booking.model.auth.User;
import ru.skillFactory.booking.service.BookingService;
import ru.skillFactory.booking.service.UserService;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Booking Management", description = "API for managing hotel bookings")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {

    private final BookingService bookingService;
    private final UserService userService;

    @PostMapping("/booking")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create a new booking", description = "Create a new hotel booking for the authenticated user")
    public ResponseEntity<BookingResponseDto> createBooking(@Valid @RequestBody BookingRequestDto request) {
        User currentUser = userService.getCurrentUser();
        BookingResponseDto booking = bookingService.createBooking(request, currentUser);
        return ResponseEntity.ok(booking);
    }

    @GetMapping("/bookings")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get user bookings", description = "Get all bookings for the authenticated user with optional pagination and filtering")
    public ResponseEntity<?> getUserBookings(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size,
            @RequestParam(required = false) ru.skillFactory.booking.model.BookingStatus status) {
        User currentUser = userService.getCurrentUser();

        if (page == 0 && size == 20 && status == null) {
            List<BookingResponseDto> bookings = bookingService.getUserBookings(currentUser);
            return ResponseEntity.ok(bookings);
        }

        ru.skillFactory.booking.dto.booking.PageableBookingResponseDto result =
                bookingService.getUserBookings(currentUser, page, size, status);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/booking/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get booking by ID", description = "Get a specific booking by its ID")
    public ResponseEntity<BookingResponseDto> getBookingById(@PathVariable UUID id) {
        User currentUser = userService.getCurrentUser();
        BookingResponseDto booking = bookingService.getBookingById(id, currentUser);
        return ResponseEntity.ok(booking);
    }

    @DeleteMapping("/booking/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Cancel booking", description = "Cancel a booking by its ID")
    public ResponseEntity<Void> cancelBooking(@PathVariable UUID id) {
        User currentUser = userService.getCurrentUser();
        bookingService.cancelBooking(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
