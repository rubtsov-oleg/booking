package ru.skillFactory.booking.service;

import java.time.LocalDate;
import java.util.UUID;

public interface AvailabilityService {

    void confirmAvailability(UUID roomId, LocalDate start, LocalDate end, String requestId, UUID bookingId);

    void release(UUID roomId, String requestId);
}
