package ru.skillFactory.booking.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class HotelDto {
    private UUID id;
    private String name;
    private String address;
}
