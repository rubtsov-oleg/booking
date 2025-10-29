package ru.skillFactory.booking.client;

import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import ru.skillFactory.booking.config.FeignConfig;
import ru.skillFactory.booking.dto.hotel.RoomDto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@FeignClient(name = "hotel-service", configuration = FeignConfig.class)
public interface HotelServiceClient {

    @GetMapping("/api/rooms")
    List<RoomDto> getAvailableRooms(@RequestParam("startDate") LocalDate startDate,
                                    @RequestParam("endDate") LocalDate endDate);

    @GetMapping("/api/rooms/recommend")
    List<RoomDto> getRecommendedRooms(@RequestParam("startDate") LocalDate startDate,
                                      @RequestParam("endDate") LocalDate endDate);

    @PostMapping("/api/rooms/{roomId}/confirm-availability")
    void confirmAvailability(@PathVariable("roomId") UUID roomId,
                             @RequestBody AvailabilityRequest request);

    @PostMapping("/api/rooms/{roomId}/release")
    void releaseRoom(@PathVariable("roomId") UUID roomId,
                     @RequestBody AvailabilityRequest request);

    @Data
    class AvailabilityRequest {
        private LocalDate startDate;
        private LocalDate endDate;
        private String requestId;
        private UUID bookingId;
    }
}
