package ru.skillFactory.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomStatisticsDto {
    private UUID roomId;
    private String roomNumber;
    private UUID hotelId;
    private String hotelName;
    private long timesBooked;
    private boolean available;
    private double occupancyRate;
}
