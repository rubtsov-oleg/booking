package ru.skillFactory.booking.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ru.skillFactory.booking.client.HotelServiceClient;
import ru.skillFactory.booking.dto.booking.BookingRequestDto;
import ru.skillFactory.booking.dto.booking.BookingResponseDto;
import ru.skillFactory.booking.dto.booking.PageableBookingResponseDto;
import ru.skillFactory.booking.dto.hotel.RoomDto;
import ru.skillFactory.booking.mapper.BookingMapper;
import ru.skillFactory.booking.model.Booking;
import ru.skillFactory.booking.model.BookingStatus;
import ru.skillFactory.booking.model.auth.User;
import ru.skillFactory.booking.repository.BookingRepository;
import ru.skillFactory.booking.service.BookingService;
import ru.skillFactory.booking.exception.BookingConflictException;
import ru.skillFactory.booking.exception.ResourceNotFoundException;
import ru.skillFactory.booking.exception.AccessDeniedException;
import ru.skillFactory.booking.exception.BusinessException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final HotelServiceClient hotelServiceClient;
    private final BookingMapper bookingMapper;

    private final ConcurrentHashMap<UUID, Lock> roomLocks = new ConcurrentHashMap<>();

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponseDto createBooking(BookingRequestDto request, User user) {
        String requestId = UUID.randomUUID().toString();
        String correlationId = "BOOKING_" + requestId;

        log.info("Starting booking creation process. CorrelationId: {}, User: {}, Request: {}",
                correlationId, user.getUsername(), request);

        try {
            Booking booking = createPendingBooking(request, user, requestId);

            confirmRoomAvailability(booking, requestId);

            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

            log.info("Booking created successfully. CorrelationId: {}, BookingId: {}",
                    correlationId, booking.getId());

            return bookingMapper.toResponseDto(booking);

        } catch (Exception e) {
            log.error("Error during booking creation. CorrelationId: {}, Error: {}",
                    correlationId, e.getMessage(), e);

            compensateBooking(requestId, e.getMessage());
            throw new BusinessException("Failed to create booking: " + e.getMessage(), e);
        }
    }

    private Booking createPendingBooking(BookingRequestDto request, User user, String requestId) {
        if (bookingRepository.findByRequestId(requestId).isPresent()) {
            throw new BusinessException("Booking with requestId already exists: " + requestId);
        }

        validateBookingDates(request.getStartDate(), request.getEndDate());

        UUID roomId;
        if (request.isAutoSelect()) {
            roomId = selectRecommendedRoom(request.getStartDate(), request.getEndDate());
        } else {
            if (request.getRoomId() == null) {
                throw new IllegalArgumentException("Room ID is required when autoSelect is false");
            }
            roomId = request.getRoomId();
        }

        Lock lock = roomLocks.computeIfAbsent(roomId, k -> new ReentrantLock());
        lock.lock();
        try {
            checkBookingConflicts(roomId, request.getStartDate(), request.getEndDate());

            Booking booking = Booking.builder()
                    .user(user)
                    .roomId(roomId)
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .status(BookingStatus.PENDING)
                    .requestId(requestId)
                    .build();

            return bookingRepository.save(booking);
        } finally {
            lock.unlock();
        }
    }

    private void confirmRoomAvailability(Booking booking, String requestId) {
        try {
            HotelServiceClient.AvailabilityRequest availabilityRequest = new HotelServiceClient.AvailabilityRequest();
            availabilityRequest.setStartDate(booking.getStartDate());
            availabilityRequest.setEndDate(booking.getEndDate());
            availabilityRequest.setRequestId(requestId);
            availabilityRequest.setBookingId(booking.getId());

            hotelServiceClient.confirmAvailability(booking.getRoomId(), availabilityRequest);

            log.info("Room availability confirmed. BookingId: {}, RoomId: {}",
                    booking.getId(), booking.getRoomId());

        } catch (Exception e) {
            log.error("Failed to confirm room availability. BookingId: {}, Error: {}",
                    booking.getId(), e.getMessage(), e);
            throw new BusinessException("Room availability confirmation failed", e);
        }
    }

    private void compensateBooking(String requestId, String reason) {
        try {
            bookingRepository.findByRequestId(requestId).ifPresent(booking -> {
                booking.setStatus(BookingStatus.CANCELLED);
                bookingRepository.save(booking);

                try {
                    HotelServiceClient.AvailabilityRequest releaseRequest = new HotelServiceClient.AvailabilityRequest();
                    releaseRequest.setRequestId(requestId);
                    hotelServiceClient.releaseRoom(booking.getRoomId(), releaseRequest);
                } catch (Exception e) {
                    log.error("Failed to release room during compensation. BookingId: {}, Error: {}",
                            booking.getId(), e.getMessage());
                }
            });

            log.info("Booking compensation completed. RequestId: {}, Reason: {}", requestId, reason);

        } catch (Exception e) {
            log.error("Error during booking compensation. RequestId: {}, Error: {}",
                    requestId, e.getMessage(), e);
        }
    }

    private UUID selectRecommendedRoom(LocalDate startDate, LocalDate endDate) {
        List<RoomDto> recommendedRooms = hotelServiceClient.getRecommendedRooms(startDate, endDate);

        if (recommendedRooms.isEmpty()) {
            throw new BusinessException("No available rooms for the selected dates");
        }

        return recommendedRooms.get(0).getId();
    }

    private void validateBookingDates(LocalDate startDate, LocalDate endDate) {
        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Start date cannot be in the past");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
    }

    private void checkBookingConflicts(UUID roomId, LocalDate startDate, LocalDate endDate) {
        List<Booking> conflictingBookings = bookingRepository.findConflictingBookings(roomId, startDate, endDate);
        if (!conflictingBookings.isEmpty()) {
            throw new BookingConflictException("Room is not available for the selected dates");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getUserBookings(User user) {
        List<Booking> bookings = bookingRepository.findByUserOrderByCreatedAtDesc(user);
        return bookings.stream()
                .map(bookingMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageableBookingResponseDto getUserBookings(User user, int page, int size, BookingStatus status) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Booking> bookingPage;

        if (status != null) {
            bookingPage = bookingRepository.findByUserAndStatusOrderByCreatedAtDesc(user, status, pageable);
        } else {
            bookingPage = bookingRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        }

        List<BookingResponseDto> content = bookingPage.getContent().stream()
                .map(bookingMapper::toResponseDto)
                .collect(Collectors.toList());

        return PageableBookingResponseDto.builder()
                .content(content)
                .page(bookingPage.getNumber())
                .size(bookingPage.getSize())
                .totalElements(bookingPage.getTotalElements())
                .totalPages(bookingPage.getTotalPages())
                .hasNext(bookingPage.hasNext())
                .hasPrevious(bookingPage.hasPrevious())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponseDto getBookingById(UUID bookingId, User user) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        return bookingMapper.toResponseDto(booking);
    }

    @Override
    @Transactional
    public void cancelBooking(UUID bookingId, User user) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        try {
            HotelServiceClient.AvailabilityRequest releaseRequest = new HotelServiceClient.AvailabilityRequest();
            releaseRequest.setRequestId(booking.getRequestId());
            hotelServiceClient.releaseRoom(booking.getRoomId(), releaseRequest);
        } catch (Exception e) {
            log.error("Failed to release room during cancellation. BookingId: {}, Error: {}",
                    bookingId, e.getMessage());
        }
    }

    @Override
    @Scheduled(fixedRate = 60000)
    @Async
    @Transactional
    public void processExpiredBookings() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(5);
        List<Booking> expiredBookings = bookingRepository.findExpiredPendingBookings(cutoffTime);

        for (Booking booking : expiredBookings) {
            log.info("Processing expired booking: {}", booking.getId());
            compensateBooking(booking.getRequestId(), "Booking expired");
        }
    }
}
