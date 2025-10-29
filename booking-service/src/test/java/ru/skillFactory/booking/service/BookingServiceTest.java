package ru.skillFactory.booking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.skillFactory.booking.client.HotelServiceClient;
import ru.skillFactory.booking.dto.booking.BookingRequestDto;
import ru.skillFactory.booking.dto.booking.BookingResponseDto;
import ru.skillFactory.booking.dto.hotel.RoomDto;
import ru.skillFactory.booking.exception.AccessDeniedException;
import ru.skillFactory.booking.exception.BusinessException;
import ru.skillFactory.booking.exception.ResourceNotFoundException;
import ru.skillFactory.booking.mapper.BookingMapper;
import ru.skillFactory.booking.model.Booking;
import ru.skillFactory.booking.model.BookingStatus;
import ru.skillFactory.booking.model.auth.Role;
import ru.skillFactory.booking.model.auth.User;
import ru.skillFactory.booking.repository.BookingRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private HotelServiceClient hotelServiceClient;

    @Mock
    private BookingMapper bookingMapper;

    @InjectMocks
    private ru.skillFactory.booking.service.impl.BookingServiceImpl bookingService;

    private User testUser;
    private BookingRequestDto validRequest;
    private Booking testBooking;
    private RoomDto testRoom;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser");
        testUser.setRole(Role.USER);

        validRequest = new BookingRequestDto();
        validRequest.setRoomId(UUID.randomUUID());
        validRequest.setStartDate(LocalDate.now().plusDays(1));
        validRequest.setEndDate(LocalDate.now().plusDays(3));
        validRequest.setAutoSelect(false);

        testBooking = Booking.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .roomId(validRequest.getRoomId())
                .startDate(validRequest.getStartDate())
                .endDate(validRequest.getEndDate())
                .status(BookingStatus.PENDING)
                .requestId("test-request-id")
                .build();

        testRoom = new RoomDto();
        testRoom.setId(validRequest.getRoomId());
        testRoom.setNumber("101");
        testRoom.setAvailable(true);
        testRoom.setTimesBooked(0);
    }

    @Test
    void testCreateBooking_Success() throws Exception {
        when(bookingRepository.findByRequestId(anyString())).thenReturn(Optional.empty());
        when(bookingRepository.findConflictingBookings(any(), any(), any())).thenReturn(List.of());
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);
        when(bookingMapper.toResponseDto(any(Booking.class))).thenReturn(BookingResponseDto.builder().build());

        BookingResponseDto result = bookingService.createBooking(validRequest, testUser);

        assertNotNull(result);

        verify(bookingRepository, times(2)).save(any(Booking.class));
        verify(hotelServiceClient).confirmAvailability(any(), any());
    }

    @Test
    void testCreateBooking_DuplicateRequestId_ShouldThrowException() {
        when(bookingRepository.findByRequestId(anyString())).thenReturn(Optional.of(testBooking));

        assertThrows(BusinessException.class, () ->
                bookingService.createBooking(validRequest, testUser));
    }

    @Test
    void testCreateBooking_InvalidDates_ShouldThrowException() {
        validRequest.setStartDate(LocalDate.now().minusDays(1));

        assertThrows(BusinessException.class, () ->
                bookingService.createBooking(validRequest, testUser));
    }

    @Test
    void testCreateBooking_EndDateBeforeStartDate_ShouldThrowException() {
        validRequest.setStartDate(LocalDate.now().plusDays(3));
        validRequest.setEndDate(LocalDate.now().plusDays(1));

        assertThrows(BusinessException.class, () ->
                bookingService.createBooking(validRequest, testUser));
    }

    @Test
    void testCreateBooking_WithAutoSelect() throws Exception {
        validRequest.setAutoSelect(true);
        validRequest.setRoomId(null);

        when(bookingRepository.findByRequestId(anyString())).thenReturn(Optional.empty());
        when(hotelServiceClient.getRecommendedRooms(any(), any())).thenReturn(List.of(testRoom));
        when(bookingRepository.findConflictingBookings(any(), any(), any())).thenReturn(List.of());
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);
        when(bookingMapper.toResponseDto(any(Booking.class))).thenReturn(BookingResponseDto.builder().build());

        BookingResponseDto result = bookingService.createBooking(validRequest, testUser);

        assertNotNull(result);
        verify(hotelServiceClient).getRecommendedRooms(any(), any());
        verify(hotelServiceClient).confirmAvailability(any(), any());
        verify(bookingRepository, times(2)).save(any(Booking.class));
    }

    @Test
    void testCreateBooking_NoAvailableRooms_ShouldThrowException() {
        validRequest.setAutoSelect(true);
        validRequest.setRoomId(null);

        when(bookingRepository.findByRequestId(anyString())).thenReturn(Optional.empty());
        when(hotelServiceClient.getRecommendedRooms(any(), any())).thenReturn(List.of());

        assertThrows(BusinessException.class, () ->
                bookingService.createBooking(validRequest, testUser));
    }

    @Test
    void testCreateBooking_RoomConflict_ShouldThrowException() {
        when(bookingRepository.findByRequestId(anyString())).thenReturn(Optional.empty());
        when(bookingRepository.findConflictingBookings(any(), any(), any())).thenReturn(List.of(testBooking));

        assertThrows(BusinessException.class, () ->
                bookingService.createBooking(validRequest, testUser));
    }

    @Test
    void testGetUserBookings_Success() {
        when(bookingRepository.findByUserOrderByCreatedAtDesc(testUser)).thenReturn(List.of(testBooking));
        when(bookingMapper.toResponseDto(any(Booking.class))).thenReturn(BookingResponseDto.builder().build());

        List<BookingResponseDto> result = bookingService.getUserBookings(testUser);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bookingRepository).findByUserOrderByCreatedAtDesc(testUser);
    }

    @Test
    void testGetBookingById_Success() {
        when(bookingRepository.findById(testBooking.getId())).thenReturn(Optional.of(testBooking));
        when(bookingMapper.toResponseDto(any(Booking.class))).thenReturn(BookingResponseDto.builder().build());

        BookingResponseDto result = bookingService.getBookingById(testBooking.getId(), testUser);

        assertNotNull(result);
        verify(bookingRepository).findById(testBooking.getId());
    }

    @Test
    void testGetBookingById_NotFound_ShouldThrowException() {
        when(bookingRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                bookingService.getBookingById(UUID.randomUUID(), testUser));
    }

    @Test
    void testGetBookingById_WrongUser_ShouldThrowException() {
        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());

        when(bookingRepository.findById(testBooking.getId())).thenReturn(Optional.of(testBooking));

        assertThrows(AccessDeniedException.class, () ->
                bookingService.getBookingById(testBooking.getId(), otherUser));
    }

    @Test
    void testCancelBooking_Success() {
        testBooking.setStatus(BookingStatus.CONFIRMED);
        when(bookingRepository.findById(testBooking.getId())).thenReturn(Optional.of(testBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(testBooking);

        bookingService.cancelBooking(testBooking.getId(), testUser);

        verify(bookingRepository).save(testBooking);
        verify(hotelServiceClient).releaseRoom(any(), any());
    }

    @Test
    void testCancelBooking_AlreadyCancelled_ShouldThrowException() {
        testBooking.setStatus(BookingStatus.CANCELLED);
        when(bookingRepository.findById(testBooking.getId())).thenReturn(Optional.of(testBooking));

        assertThrows(BusinessException.class, () ->
                bookingService.cancelBooking(testBooking.getId(), testUser));
    }

    @Test
    void testCancelBooking_WrongUser_ShouldThrowException() {
        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());

        when(bookingRepository.findById(testBooking.getId())).thenReturn(Optional.of(testBooking));

        assertThrows(AccessDeniedException.class, () ->
                bookingService.cancelBooking(testBooking.getId(), otherUser));
    }
}
