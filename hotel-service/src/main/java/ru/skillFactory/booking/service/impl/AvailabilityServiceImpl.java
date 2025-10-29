package ru.skillFactory.booking.service.impl;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.skillFactory.booking.model.Room;
import ru.skillFactory.booking.model.RoomBooking;
import ru.skillFactory.booking.model.RoomLock;
import ru.skillFactory.booking.repository.RoomBookingRepository;
import ru.skillFactory.booking.repository.RoomLockRepository;
import ru.skillFactory.booking.repository.RoomRepository;
import ru.skillFactory.booking.service.AvailabilityService;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AvailabilityServiceImpl implements AvailabilityService {

    private static final Logger log = LoggerFactory.getLogger(AvailabilityServiceImpl.class);

    private final RoomRepository rooms;
    private final RoomBookingRepository bookings;
    private final RoomLockRepository locks;

    @Override
    public void confirmAvailability(UUID roomId, LocalDate start, LocalDate end, String requestId, UUID bookingId) {
        if (!start.isBefore(end)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date range");

        Optional<RoomLock> existing = locks.findByRequestId(requestId);
        if (existing.isPresent()) {
            log.info("confirmAvailability idempotent hit requestId={}", requestId);
            return;
        }
        if (bookings.findByRequestId(requestId).isPresent()) {
            log.info("confirmAvailability idempotent booking present requestId={}", requestId);
            return;
        }

        Room room = rooms.findById(roomId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        boolean collision = rooms.findAvailable(start, end).stream().noneMatch(r -> r.getId().equals(roomId));
        if (collision) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room is not available for the given dates");
        }

        RoomBooking booking = RoomBooking.builder()
                .room(room)
                .startDate(start)
                .endDate(end)
                .bookingId(bookingId)
                .requestId(requestId)
                .build();
        bookings.save(booking);

        RoomLock lock = RoomLock.builder()
                .room(room)
                .startDate(start)
                .endDate(end)
                .requestId(requestId)
                .bookingId(bookingId)
                .appliedToStats(true)
                .createdAt(Instant.now())
                .build();
        locks.save(lock);

        room.setTimesBooked(room.getTimesBooked() + 1);

        log.info("confirmAvailability OK roomId={}, requestId={}, bookingId={}", roomId, requestId, bookingId);
    }

    @Override
    public void release(UUID roomId, String requestId) {
        Optional<RoomLock> lockOpt = locks.findByRequestId(requestId);
        Optional<RoomBooking> bookOpt = bookings.findByRequestId(requestId);

        if (lockOpt.isEmpty() && bookOpt.isEmpty()) {
            log.info("release idempotent: nothing to release for requestId={}", requestId);
            return;
        }

        if (lockOpt.isPresent()) {
            RoomLock lock = lockOpt.get();
            if (lock.isAppliedToStats()) {
                Room room = lock.getRoom();
                long v = room.getTimesBooked();
                room.setTimesBooked(Math.max(0, v - 1));
            }
            locks.delete(lock);
        }
        bookOpt.ifPresent(bookings::delete);

        log.info("release OK roomId={}, requestId={}", roomId, requestId);
    }
}
