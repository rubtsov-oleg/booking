package ru.skillFactory.booking.service;

import ru.skillFactory.booking.dto.HotelDto;

import java.util.List;
import java.util.UUID;

public interface HotelService {
    HotelDto create(HotelDto dto);

    HotelDto update(UUID id, HotelDto dto);

    void delete(UUID id);

    HotelDto get(UUID id);

    List<HotelDto> list();
}
