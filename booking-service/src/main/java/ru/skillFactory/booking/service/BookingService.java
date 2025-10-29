package ru.skillFactory.booking.service;

import ru.skillFactory.booking.dto.booking.BookingRequestDto;
import ru.skillFactory.booking.dto.booking.BookingResponseDto;
import ru.skillFactory.booking.dto.booking.PageableBookingResponseDto;
import ru.skillFactory.booking.model.auth.User;
import ru.skillFactory.booking.model.BookingStatus;

import java.util.List;
import java.util.UUID;

public interface BookingService {

    BookingResponseDto createBooking(BookingRequestDto request, User user);

    List<BookingResponseDto> getUserBookings(User user);

    PageableBookingResponseDto getUserBookings(User user, int page, int size, BookingStatus status);

    BookingResponseDto getBookingById(UUID bookingId, User user);

    void cancelBooking(UUID bookingId, User user);

    void processExpiredBookings();
}
