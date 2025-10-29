package ru.skillFactory.booking.dto.hotel;

import lombok.Data;

import java.util.UUID;

@Data
public class RoomDto {
    private UUID id;
    private UUID hotelId;
    private String number;
    private boolean available;
    private long timesBooked;
}
