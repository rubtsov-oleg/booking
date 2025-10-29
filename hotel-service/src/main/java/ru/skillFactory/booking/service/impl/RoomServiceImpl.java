package ru.skillFactory.booking.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.skillFactory.booking.dto.RoomDto;
import ru.skillFactory.booking.dto.RoomStatisticsDto;
import ru.skillFactory.booking.mapper.RoomMapper;
import ru.skillFactory.booking.model.Hotel;
import ru.skillFactory.booking.model.Room;
import ru.skillFactory.booking.repository.HotelRepository;
import ru.skillFactory.booking.repository.RoomRepository;
import ru.skillFactory.booking.service.RoomService;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RoomServiceImpl implements RoomService {

    private final RoomRepository rooms;
    private final HotelRepository hotels;
    private final RoomMapper roomMapper;

    @Override
    public RoomDto create(RoomDto dto, UUID hotelId) {
        Hotel hotel = hotels.findById(hotelId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found"));
        Room room = Room.builder()
                .hotel(hotel)
                .number(dto.getNumber())
                .available(dto.isAvailable())
                .timesBooked(0)
                .version(0L)
                .build();
        Room saved = rooms.save(room);
        return roomMapper.toDto(saved);
    }

    @Override
    public RoomDto update(UUID id, RoomDto dto) {
        Room existing = rooms.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
        existing.setNumber(dto.getNumber());
        existing.setAvailable(dto.isAvailable());
        Room saved = rooms.save(existing);
        return roomMapper.toDto(saved);
    }

    @Override
    public void delete(UUID id) {
        rooms.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public RoomDto get(UUID id) {
        Room room = rooms.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
        return roomMapper.toDto(room);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomDto> findAvailable(LocalDate start, LocalDate end) {
        List<Room> rooms = this.rooms.findAvailable(start, end);
        return rooms.stream().map(roomMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomDto> findRecommended(LocalDate start, LocalDate end) {
        List<Room> rooms = this.rooms.findRecommended(start, end);
        return rooms.stream().map(roomMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomDto> findAll(UUID hotelId, Boolean available, String sortBy, String sortOrder) {
        List<Room> roomList = rooms.findAll();

        if (hotelId != null) {
            roomList = roomList.stream()
                    .filter(r -> r.getHotel().getId().equals(hotelId))
                    .collect(Collectors.toList());
        }
        if (available != null) {
            roomList = roomList.stream()
                    .filter(r -> r.isAvailable() == available)
                    .collect(Collectors.toList());
        }

        Comparator<Room> comparator = getComparator(sortBy);
        if ("DESC".equalsIgnoreCase(sortOrder)) {
            comparator = comparator.reversed();
        }
        roomList.sort(comparator);

        return roomList.stream().map(roomMapper::toDto).collect(Collectors.toList());
    }

    private Comparator<Room> getComparator(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "number" -> Comparator.comparing(Room::getNumber);
            case "timesbooked", "times_booked" -> Comparator.comparingLong(Room::getTimesBooked)
                    .thenComparing(Room::getId);
            case "hotel" -> Comparator.comparing(r -> r.getHotel().getName());
            default -> Comparator.comparingLong(Room::getTimesBooked)
                    .thenComparing(Room::getId);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomStatisticsDto> getRoomStatistics(UUID hotelId) {
        List<Room> allRooms = rooms.findAll();

        if (hotelId != null) {
            allRooms = allRooms.stream()
                    .filter(r -> r.getHotel().getId().equals(hotelId))
                    .collect(Collectors.toList());
        }

        long maxBookings = allRooms.stream()
                .mapToLong(Room::getTimesBooked)
                .max()
                .orElse(1L);

        final long max = maxBookings > 0 ? maxBookings : 1L;

        return allRooms.stream()
                .map(room -> {
                    double occupancyRate = max > 0
                            ? (double) room.getTimesBooked() / max * 100.0
                            : 0.0;

                    return RoomStatisticsDto.builder()
                            .roomId(room.getId())
                            .roomNumber(room.getNumber())
                            .hotelId(room.getHotel().getId())
                            .hotelName(room.getHotel().getName())
                            .timesBooked(room.getTimesBooked())
                            .available(room.isAvailable())
                            .occupancyRate(Math.round(occupancyRate * 100.0) / 100.0)
                            .build();
                })
                .sorted(Comparator.comparingLong(RoomStatisticsDto::getTimesBooked).reversed())
                .collect(Collectors.toList());
    }
}
