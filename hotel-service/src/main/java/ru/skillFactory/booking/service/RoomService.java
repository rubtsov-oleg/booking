package ru.skillFactory.booking.service;

import ru.skillFactory.booking.dto.RoomDto;
import ru.skillFactory.booking.dto.RoomStatisticsDto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RoomService {
    RoomDto create(RoomDto dto, UUID hotelId);

    RoomDto update(UUID id, RoomDto dto);

    void delete(UUID id);

    RoomDto get(UUID id);

    List<RoomDto> findAvailable(LocalDate start, LocalDate end);

    List<RoomDto> findRecommended(LocalDate start, LocalDate end);

    List<RoomDto> findAll(UUID hotelId, Boolean available, String sortBy, String sortOrder);

    List<RoomStatisticsDto> getRoomStatistics(UUID hotelId);
}
