package ru.skillFactory.booking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.skillFactory.booking.dto.HotelDto;
import ru.skillFactory.booking.mapper.HotelMapper;
import ru.skillFactory.booking.model.Hotel;
import ru.skillFactory.booking.repository.HotelRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private HotelMapper hotelMapper;

    @InjectMocks
    private ru.skillFactory.booking.service.impl.HotelServiceImpl hotelService;

    private Hotel testHotel;
    private HotelDto testHotelDto;

    @BeforeEach
    void setUp() {
        testHotel = Hotel.builder()
                .id(UUID.randomUUID())
                .name("Test Hotel")
                .address("Test Address")
                .build();

        testHotelDto = new HotelDto();
        testHotelDto.setId(testHotel.getId());
        testHotelDto.setName("Test Hotel");
        testHotelDto.setAddress("Test Address");
    }

    @Test
    void testCreate_Success() {
        HotelDto dto = new HotelDto();
        dto.setName("Test Hotel");
        dto.setAddress("Test Address");

        when(hotelRepository.save(any(Hotel.class))).thenReturn(testHotel);
        when(hotelMapper.toDto(testHotel)).thenReturn(testHotelDto);

        HotelDto result = hotelService.create(dto);

        assertNotNull(result);
        assertEquals(testHotelDto.getName(), result.getName());
        verify(hotelRepository).save(any(Hotel.class));
        verify(hotelMapper).toDto(testHotel);
    }

    @Test
    void testUpdate_Success() {
        HotelDto dto = new HotelDto();
        dto.setName("Updated Hotel");
        dto.setAddress("Updated Address");

        when(hotelRepository.findById(testHotel.getId())).thenReturn(Optional.of(testHotel));
        when(hotelRepository.save(any(Hotel.class))).thenReturn(testHotel);
        when(hotelMapper.toDto(testHotel)).thenReturn(testHotelDto);

        HotelDto result = hotelService.update(testHotel.getId(), dto);

        assertNotNull(result);
        verify(hotelRepository).findById(testHotel.getId());
        verify(hotelRepository).save(testHotel);
        verify(hotelMapper).toDto(testHotel);
    }

    @Test
    void testUpdate_NotFound_ShouldThrowException() {
        when(hotelRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                hotelService.update(UUID.randomUUID(), testHotelDto));
    }

    @Test
    void testDelete_Success() {
        doNothing().when(hotelRepository).deleteById(testHotel.getId());

        hotelService.delete(testHotel.getId());

        verify(hotelRepository).deleteById(testHotel.getId());
    }

    @Test
    void testGet_Success() {
        when(hotelRepository.findById(testHotel.getId())).thenReturn(Optional.of(testHotel));
        when(hotelMapper.toDto(testHotel)).thenReturn(testHotelDto);

        HotelDto result = hotelService.get(testHotel.getId());

        assertNotNull(result);
        assertEquals(testHotelDto.getName(), result.getName());
        verify(hotelRepository).findById(testHotel.getId());
        verify(hotelMapper).toDto(testHotel);
    }

    @Test
    void testGet_NotFound_ShouldThrowException() {
        when(hotelRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                hotelService.get(UUID.randomUUID()));
    }

    @Test
    void testList_Success() {
        List<Hotel> hotels = List.of(testHotel);
        when(hotelRepository.findAll()).thenReturn(hotels);
        when(hotelMapper.toDto(testHotel)).thenReturn(testHotelDto);

        List<HotelDto> result = hotelService.list();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testHotelDto.getName(), result.get(0).getName());
        verify(hotelRepository).findAll();
        verify(hotelMapper).toDto(testHotel);
    }
}
