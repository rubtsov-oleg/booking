package ru.skillFactory.booking.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.skillFactory.booking.dto.HotelDto;
import ru.skillFactory.booking.service.HotelService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
@Tag(name = "Hotel Management", description = "API for managing hotels")
@SecurityRequirement(name = "bearerAuth")
public class HotelController {

    private final HotelService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create hotel", description = "Create a new hotel (ADMIN only)")
    public ResponseEntity<HotelDto> create(@RequestBody HotelDto dto) {
        HotelDto result = service.create(dto);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update hotel", description = "Update hotel information (ADMIN only)")
    public ResponseEntity<HotelDto> update(@PathVariable UUID id, @RequestBody HotelDto dto) {
        HotelDto result = service.update(id, dto);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete hotel", description = "Delete hotel (ADMIN only)")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Get hotels", description = "Get list of all hotels")
    public ResponseEntity<List<HotelDto>> list() {
        List<HotelDto> hotels = service.list();
        return ResponseEntity.ok(hotels);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get hotel by ID", description = "Get hotel by its ID")
    public ResponseEntity<HotelDto> get(@PathVariable UUID id) {
        HotelDto hotel = service.get(id);
        return ResponseEntity.ok(hotel);
    }
}
