package ru.skillFactory.booking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import ru.skillFactory.booking.model.Hotel;
import ru.skillFactory.booking.model.Room;
import ru.skillFactory.booking.model.RoomBooking;
import ru.skillFactory.booking.model.RoomLock;
import ru.skillFactory.booking.repository.RoomBookingRepository;
import ru.skillFactory.booking.repository.RoomLockRepository;
import ru.skillFactory.booking.repository.RoomRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private RoomBookingRepository roomBookingRepository;

    @Mock
    private RoomLockRepository roomLockRepository;

    @InjectMocks
    private ru.skillFactory.booking.service.impl.AvailabilityServiceImpl availabilityService;

    private Hotel testHotel;
    private Room testRoom;
    private String requestId;
    private UUID bookingId;
    private LocalDate startDate;
    private LocalDate endDate;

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
                .version(0L)
                .build();

        requestId = "test-request-id";
        bookingId = UUID.randomUUID();
        startDate = LocalDate.now().plusDays(1);
        endDate = LocalDate.now().plusDays(3);
    }

    @Test
    void testConfirmAvailability_Success() {
        when(roomLockRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
        when(roomBookingRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
        when(roomRepository.findById(testRoom.getId())).thenReturn(Optional.of(testRoom));
        when(roomRepository.findAvailable(startDate, endDate)).thenReturn(List.of(testRoom));
        when(roomBookingRepository.save(any(RoomBooking.class))).thenReturn(new RoomBooking());
        when(roomLockRepository.save(any(RoomLock.class))).thenReturn(new RoomLock());

        assertDoesNotThrow(() ->
                availabilityService.confirmAvailability(testRoom.getId(), startDate, endDate, requestId, bookingId));

        verify(roomBookingRepository).save(any(RoomBooking.class));
        verify(roomLockRepository).save(any(RoomLock.class));
    }

    @Test
    void testConfirmAvailability_InvalidDateRange_ShouldThrowException() {
        LocalDate invalidStartDate = LocalDate.now().plusDays(3);
        LocalDate invalidEndDate = LocalDate.now().plusDays(1);

        assertThrows(ResponseStatusException.class, () ->
                availabilityService.confirmAvailability(testRoom.getId(), invalidStartDate, invalidEndDate, requestId, bookingId));
    }

    @Test
    void testConfirmAvailability_ExistingLock_ShouldReturnEarly() {
        RoomLock existingLock = new RoomLock();
        when(roomLockRepository.findByRequestId(requestId)).thenReturn(Optional.of(existingLock));

        assertDoesNotThrow(() ->
                availabilityService.confirmAvailability(testRoom.getId(), startDate, endDate, requestId, bookingId));

        verify(roomRepository, never()).findById(any());
    }

    @Test
    void testConfirmAvailability_ExistingBooking_ShouldReturnEarly() {
        RoomBooking existingBooking = new RoomBooking();
        when(roomLockRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
        when(roomBookingRepository.findByRequestId(requestId)).thenReturn(Optional.of(existingBooking));

        assertDoesNotThrow(() ->
                availabilityService.confirmAvailability(testRoom.getId(), startDate, endDate, requestId, bookingId));

        verify(roomRepository, never()).findById(any());
    }

    @Test
    void testConfirmAvailability_RoomNotFound_ShouldThrowException() {
        when(roomLockRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
        when(roomBookingRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
        when(roomRepository.findById(testRoom.getId())).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () ->
                availabilityService.confirmAvailability(testRoom.getId(), startDate, endDate, requestId, bookingId));
    }

    @Test
    void testConfirmAvailability_RoomNotAvailable_ShouldThrowException() {
        when(roomLockRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
        when(roomBookingRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
        when(roomRepository.findById(testRoom.getId())).thenReturn(Optional.of(testRoom));
        when(roomRepository.findAvailable(startDate, endDate)).thenReturn(List.of());

        assertThrows(ResponseStatusException.class, () ->
                availabilityService.confirmAvailability(testRoom.getId(), startDate, endDate, requestId, bookingId));
    }

    @Test
    void testRelease_Success() {
        RoomLock lock = RoomLock.builder()
                .room(testRoom)
                .appliedToStats(true)
                .build();
        RoomBooking booking = new RoomBooking();

        when(roomLockRepository.findByRequestId(requestId)).thenReturn(Optional.of(lock));
        when(roomBookingRepository.findByRequestId(requestId)).thenReturn(Optional.of(booking));

        assertDoesNotThrow(() ->
                availabilityService.release(testRoom.getId(), requestId));

        verify(roomLockRepository).delete(lock);
        verify(roomBookingRepository).delete(booking);
    }

    @Test
    void testRelease_NoLockOrBooking_ShouldReturnEarly() {
        when(roomLockRepository.findByRequestId(requestId)).thenReturn(Optional.empty());
        when(roomBookingRepository.findByRequestId(requestId)).thenReturn(Optional.empty());

        assertDoesNotThrow(() ->
                availabilityService.release(testRoom.getId(), requestId));

        verify(roomLockRepository, never()).delete(any());
        verify(roomBookingRepository, never()).delete(any());
    }

    @Test
    void testRelease_WithLockNotAppliedToStats_ShouldNotDecrementTimesBooked() {
        RoomLock lock = RoomLock.builder()
                .room(testRoom)
                .appliedToStats(false)
                .build();

        when(roomLockRepository.findByRequestId(requestId)).thenReturn(Optional.of(lock));
        when(roomBookingRepository.findByRequestId(requestId)).thenReturn(Optional.empty());

        assertDoesNotThrow(() ->
                availabilityService.release(testRoom.getId(), requestId));

        verify(roomLockRepository).delete(lock);
        assertEquals(0, testRoom.getTimesBooked());
    }
}
