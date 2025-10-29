package ru.skillFactory.booking.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skillFactory.booking.dto.AvailabilityRequest;
import ru.skillFactory.booking.service.AvailabilityService;

import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class InternalAvailabilityController {

    private final AvailabilityService service;

    @PostMapping("/{id}/confirm-availability")
    public ResponseEntity<Void> confirm(@PathVariable("id") UUID roomId,
                                        @RequestBody AvailabilityRequest body) {
        service.confirmAvailability(roomId, body.getStartDate(), body.getEndDate(),
                body.getRequestId(), body.getBookingId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<Void> release(@PathVariable("id") UUID roomId,
                                        @RequestBody AvailabilityRequest body) {
        service.release(roomId, body.getRequestId());
        return ResponseEntity.ok().build();
    }
}
