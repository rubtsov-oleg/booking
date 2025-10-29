package ru.skillFactory.booking.dto.booking;

import lombok.Builder;
import lombok.Data;
import ru.skillFactory.booking.model.BookingStatus;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class BookingResponseDto {
    private UUID id;
    private UUID roomId;
    private UUID hotelId;
    private LocalDate startDate;
    private LocalDate endDate;
    private BookingStatus status;
    private String requestId;
    private String createdAt;
}
