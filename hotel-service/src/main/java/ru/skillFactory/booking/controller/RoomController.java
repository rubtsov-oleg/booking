package ru.skillFactory.booking.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.skillFactory.booking.dto.RoomDto;
import ru.skillFactory.booking.service.RoomService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@Tag(name = "Room Management", description = "API for managing hotel rooms")
@SecurityRequirement(name = "bearerAuth")
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create room", description = "Create a new room in hotel (ADMIN only)")
    public ResponseEntity<RoomDto> create(@RequestParam UUID hotelId, @RequestBody RoomDto dto) {
        RoomDto result = roomService.create(dto, hotelId);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update room", description = "Update room information (ADMIN only)")
    public ResponseEntity<RoomDto> update(@PathVariable UUID id, @RequestBody RoomDto dto) {
        RoomDto result = roomService.update(id, dto);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete room", description = "Delete room (ADMIN only)")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Get available rooms", description = "Get list of available rooms for dates")
    public ResponseEntity<List<RoomDto>> listAvailable(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<RoomDto> rooms = roomService.findAvailable(startDate, endDate);
        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/recommend")
    @Operation(summary = "Get recommended rooms", description = "Get recommended rooms sorted by times_booked")
    public ResponseEntity<List<RoomDto>> recommend(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<RoomDto> rooms = roomService.findRecommended(startDate, endDate);
        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all rooms with filters", description = "Get all rooms with optional filters (hotelId, available) and sorting (ADMIN only)")
    public ResponseEntity<List<RoomDto>> getAllRooms(
            @RequestParam(required = false) UUID hotelId,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false, defaultValue = "timesBooked") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortOrder) {

        List<RoomDto> rooms = roomService.findAll(hotelId, available, sortBy, sortOrder);
        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get room statistics", description = "Get statistics about room occupancy (ADMIN only)")
    public ResponseEntity<List<ru.skillFactory.booking.dto.RoomStatisticsDto>> getStatistics(
            @RequestParam(required = false) UUID hotelId) {

        List<ru.skillFactory.booking.dto.RoomStatisticsDto> statistics = roomService.getRoomStatistics(hotelId);
        return ResponseEntity.ok(statistics);
    }
}
