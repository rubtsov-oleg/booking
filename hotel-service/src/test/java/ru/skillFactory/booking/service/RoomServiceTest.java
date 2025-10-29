package ru.skillFactory.booking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.skillFactory.booking.dto.RoomDto;
import ru.skillFactory.booking.mapper.RoomMapper;
import ru.skillFactory.booking.model.Hotel;
import ru.skillFactory.booking.model.Room;
import ru.skillFactory.booking.repository.HotelRepository;
import ru.skillFactory.booking.repository.RoomRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private RoomMapper roomMapper;

    @InjectMocks
    private ru.skillFactory.booking.service.impl.RoomServiceImpl roomService;

    private Hotel testHotel;
    private Room testRoom;
    private RoomDto testRoomDto;

    @BeforeEach
    void setUp() {
        testHotel = Hotel.builder()
                .id(UUID.randomUUID())
                .name("Test Hotel")
                .address("Test Address")
                .build();

        testRoom = Room.builder()
                .id(UUID.randomUUID())
                .hotel(testHotel)
                .number("101")
                .available(true)
                .timesBooked(0)
                .build();

        testRoomDto = new RoomDto();
        testRoomDto.setId(testRoom.getId());
        testRoomDto.setHotelId(testHotel.getId());
        testRoomDto.setNumber("101");
        testRoomDto.setAvailable(true);
        testRoomDto.setTimesBooked(0);
    }

    @Test
    void testCreate_Success() {
        RoomDto dto = new RoomDto();
        dto.setNumber("101");
        dto.setAvailable(true);

        when(hotelRepository.findById(testHotel.getId())).thenReturn(Optional.of(testHotel));
        when(roomRepository.save(any(Room.class))).thenReturn(testRoom);
        when(roomMapper.toDto(testRoom)).thenReturn(testRoomDto);

        RoomDto result = roomService.create(dto, testHotel.getId());

        assertNotNull(result);
        assertEquals(testRoomDto.getNumber(), result.getNumber());
        verify(hotelRepository).findById(testHotel.getId());
        verify(roomRepository).save(any(Room.class));
        verify(roomMapper).toDto(testRoom);
    }

    @Test
    void testCreate_HotelNotFound_ShouldThrowException() {
        when(hotelRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                roomService.create(testRoomDto, UUID.randomUUID()));
    }

    @Test
    void testUpdate_Success() {
        RoomDto dto = new RoomDto();
        dto.setNumber("102");
        dto.setAvailable(false);

        when(roomRepository.findById(testRoom.getId())).thenReturn(Optional.of(testRoom));
        when(roomRepository.save(any(Room.class))).thenReturn(testRoom);
        when(roomMapper.toDto(testRoom)).thenReturn(testRoomDto);

        RoomDto result = roomService.update(testRoom.getId(), dto);

        assertNotNull(result);
        verify(roomRepository).findById(testRoom.getId());
        verify(roomRepository).save(testRoom);
        verify(roomMapper).toDto(testRoom);
    }

    @Test
    void testUpdate_NotFound_ShouldThrowException() {
        when(roomRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                roomService.update(UUID.randomUUID(), testRoomDto));
    }

    @Test
    void testDelete_Success() {
        doNothing().when(roomRepository).deleteById(testRoom.getId());

        roomService.delete(testRoom.getId());

        verify(roomRepository).deleteById(testRoom.getId());
    }

    @Test
    void testGet_Success() {
        when(roomRepository.findById(testRoom.getId())).thenReturn(Optional.of(testRoom));
        when(roomMapper.toDto(testRoom)).thenReturn(testRoomDto);

        RoomDto result = roomService.get(testRoom.getId());

        assertNotNull(result);
        assertEquals(testRoomDto.getNumber(), result.getNumber());
        verify(roomRepository).findById(testRoom.getId());
        verify(roomMapper).toDto(testRoom);
    }

    @Test
    void testGet_NotFound_ShouldThrowException() {
        when(roomRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                roomService.get(UUID.randomUUID()));
    }

    @Test
    void testFindAvailable_Success() {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(3);
        List<Room> rooms = List.of(testRoom);

        when(roomRepository.findAvailable(startDate, endDate)).thenReturn(rooms);
        when(roomMapper.toDto(testRoom)).thenReturn(testRoomDto);

        List<RoomDto> result = roomService.findAvailable(startDate, endDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(roomRepository).findAvailable(startDate, endDate);
        verify(roomMapper).toDto(testRoom);
    }

    @Test
    void testFindRecommended_Success() {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(3);
        List<Room> rooms = List.of(testRoom);

        when(roomRepository.findRecommended(startDate, endDate)).thenReturn(rooms);
        when(roomMapper.toDto(testRoom)).thenReturn(testRoomDto);

        List<RoomDto> result = roomService.findRecommended(startDate, endDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(roomRepository).findRecommended(startDate, endDate);
        verify(roomMapper).toDto(testRoom);
    }
}
