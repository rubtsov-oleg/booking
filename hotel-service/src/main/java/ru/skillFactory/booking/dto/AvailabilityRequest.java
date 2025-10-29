package ru.skillFactory.booking.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class AvailabilityRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    private String requestId;
    private UUID bookingId;
}
