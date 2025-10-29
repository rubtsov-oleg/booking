package ru.skillFactory.booking.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import ru.skillFactory.booking.model.Booking;
import ru.skillFactory.booking.model.BookingStatus;
import ru.skillFactory.booking.model.auth.Role;
import ru.skillFactory.booking.model.auth.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.sql.init.mode=never",
        "spring.sql.init.data-locations="
})
class BookingRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BookingRepository bookingRepository;

    private User testUser;
    private Booking testBooking;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("password");
        testUser.setRole(Role.USER);
        testUser = entityManager.persistAndFlush(testUser);

        testBooking = Booking.builder()
                .user(testUser)
                .roomId(UUID.randomUUID())
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(3))
                .status(BookingStatus.PENDING)
                .requestId("test-request-id")
                .build();
        testBooking = entityManager.persistAndFlush(testBooking);
    }

    @Test
    void testFindByUserOrderByCreatedAtDesc() {
        List<Booking> bookings = bookingRepository.findByUserOrderByCreatedAtDesc(testUser);

        assertNotNull(bookings);
        assertEquals(1, bookings.size());
        assertEquals(testBooking.getId(), bookings.get(0).getId());
    }

    @Test
    void testFindByUserAndStatusOrderByCreatedAtDesc() {
        List<Booking> bookings = bookingRepository.findByUserAndStatusOrderByCreatedAtDesc(testUser, BookingStatus.PENDING);

        assertNotNull(bookings);
        assertEquals(1, bookings.size());
        assertEquals(testBooking.getId(), bookings.get(0).getId());
    }

    @Test
    void testFindByRequestId() {
        Optional<Booking> booking = bookingRepository.findByRequestId("test-request-id");

        assertTrue(booking.isPresent());
        assertEquals(testBooking.getId(), booking.get().getId());
    }

    @Test
    void testFindByRequestId_NotFound() {
        Optional<Booking> booking = bookingRepository.findByRequestId("non-existent-request-id");

        assertFalse(booking.isPresent());
    }

    @Test
    void testFindConflictingBookings() {
        List<Booking> conflicts = bookingRepository.findConflictingBookings(
                testBooking.getRoomId(),
                testBooking.getEndDate().plusDays(1),
                testBooking.getEndDate().plusDays(3)
        );

        assertNotNull(conflicts);
        assertEquals(0, conflicts.size());
    }

    @Test
    void testFindConflictingBookings_WithConflict() {
        LocalDate conflictStartDate = testBooking.getEndDate().plusDays(1);
        LocalDate conflictEndDate = testBooking.getEndDate().plusDays(3);

        Booking conflictingBooking = Booking.builder()
                .user(testUser)
                .roomId(testBooking.getRoomId())
                .startDate(conflictStartDate)
                .endDate(conflictEndDate)
                .status(BookingStatus.CONFIRMED)
                .requestId("conflicting-request-id")
                .build();
        entityManager.persistAndFlush(conflictingBooking);

        List<Booking> conflicts = bookingRepository.findConflictingBookings(
                testBooking.getRoomId(),
                conflictStartDate,
                conflictEndDate
        );

        assertNotNull(conflicts);
        assertEquals(1, conflicts.size());
        assertEquals(conflictingBooking.getId(), conflicts.get(0).getId());
    }
}
